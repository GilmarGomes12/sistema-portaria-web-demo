package com.ghg.Portaria.domain.usuario;

import com.ghg.Portaria.domain.usuario.dto.*;
import com.ghg.Portaria.infra.security.JwtAuthFilter;
import com.ghg.Portaria.infra.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authManager;
    private final Optional<JavaMailSender> mailSender;
    private final StringRedisTemplate redisTemplate;

    @Value("${app.mail.from:}")
    private String mailFrom;

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String RATE_PREFIX = "rate:";

    // ── Login ───────────────────────────────────────────────────────────────────

    public LoginResponse login(LoginRequest request) {
        checkRateLimit("login:" + request.email(), 5, 15);
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.senha())
        );
        // Limpa o contador após login bem-sucedido
        redisTemplate.delete(RATE_PREFIX + "login:" + request.email());

        Usuario usuario = usuarioRepository.findByEmail(request.email())
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
        String accessToken  = jwtService.generateAccessToken(usuario);
        String refreshToken = jwtService.generateRefreshToken(usuario);
        return LoginResponse.of(
                accessToken,
                refreshToken,
                jwtService.getAccessTokenExpiration(),
                usuario.getNome(),
                usuario.getPerfil().name()
        );
    }

    // ── Refresh token ──────────────────────────────────────────────────────────────

    public LoginResponse refresh(RefreshTokenRequest request) {
        String token = request.refreshToken();
        if (!jwtService.isRefreshToken(token)) {
            throw new IllegalArgumentException("Token de refresh inválido ou expirado");
        }
        String email = jwtService.extractUsername(token);
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));

        // Token rotation: invalida o refresh token usado
        blacklistToken(token);

        String newAccessToken  = jwtService.generateAccessToken(usuario);
        String newRefreshToken = jwtService.generateRefreshToken(usuario);
        return LoginResponse.of(
                newAccessToken,
                newRefreshToken,
                jwtService.getAccessTokenExpiration(),
                usuario.getNome(),
                usuario.getPerfil().name()
        );
    }

    // ── Logout ──────────────────────────────────────────────────────────────────

    public void logout(String accessToken, String refreshToken) {
        if (accessToken != null) blacklistToken(accessToken);
        if (refreshToken != null) blacklistToken(refreshToken);
    }

    // ── Recuperação de senha ─────────────────────────────────────────────────────────────

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        checkRateLimit("forgot:" + request.email(), 3, 60);
        // Resposta genérica — não revela se o e-mail existe (OWASP A07)
        usuarioRepository.findByEmail(request.email()).ifPresent(usuario -> {
            resetTokenRepository.deleteAllByEmail(request.email());
            String codigo = String.format("%06d", RANDOM.nextInt(1_000_000));
            PasswordResetToken token = PasswordResetToken.builder()
                    .email(request.email())
                    .codigo(codigo)
                    .expiraEm(OffsetDateTime.now().plusMinutes(30))
                    .build();
            resetTokenRepository.save(token);
            enviarEmailRecuperacao(usuario.getNome(), request.email(), codigo);
        });
    }

    private void enviarEmailRecuperacao(String nome, String email, String codigo) {
        if (mailSender.isPresent()) {
            SimpleMailMessage msg = new SimpleMailMessage();
            if (mailFrom != null && !mailFrom.isBlank()) {
                msg.setFrom(mailFrom);
            }
            msg.setTo(email);
            msg.setSubject("Sistema de Portaria — Recuperação de Senha");
            msg.setText(String.format("""
                    Olá, %s!
                    
                    Seu código de recuperação de senha é: %s
                    
                    Ele é válido por 30 minutos.
                    Caso não tenha solicitado, ignore este e-mail.
                    """, nome, codigo));
            try {
                mailSender.get().send(msg);
                log.info("E-mail de recuperação enviado para: {}", email);
            } catch (Exception ex) {
                log.error("Falha ao enviar e-mail de recuperação: {}", ex.getMessage());
            }
        } else {
            // Em dev sem SMTP configurado, exibe apenas que o código foi gerado (sem expor o código)
            log.warn("[DEV] Código de recuperação gerado para {} (sem SMTP configurado — verifique o banco)", email);
        }
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!request.novaSenha().equals(request.confirmarSenha())) {
            throw new IllegalArgumentException("As senhas não coincidem");
        }
        PasswordResetToken token = resetTokenRepository
                .findTopByCodigoAndUsadoFalseOrderByExpiraEmDesc(request.codigo())
                .orElseThrow(() -> new IllegalArgumentException("Código inválido ou expirado"));

        // Valida que o código pertence ao e-mail informado (evita enumeração de códigos)
        if (!token.getEmail().equalsIgnoreCase(request.email())) {
            throw new IllegalArgumentException("Código inválido ou expirado");
        }

        if (!token.isValido()) {
            throw new IllegalArgumentException("Código inválido ou expirado");
        }

        Usuario usuario = usuarioRepository.findByEmail(token.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));

        usuario.setSenha(passwordEncoder.encode(request.novaSenha()));
        usuarioRepository.save(usuario);

        token.setUsado(true);
        resetTokenRepository.save(token);
    }

    // ── Cadastro e gerenciamento de usuários ───────────────────────────────────────────

    @Transactional
    public UsuarioResponse cadastrar(CadastroUsuarioRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("E-mail já cadastrado: " + request.email());
        }
        Usuario usuario = Usuario.builder()
                .nome(request.nome())
                .email(request.email())
                .senha(passwordEncoder.encode(request.senha()))
                .perfil(request.perfil())
                .build();
        Usuario usuarioSalvo = Objects.requireNonNull(usuarioRepository.save(usuario));
        return UsuarioResponse.from(usuarioSalvo);
    }

    public List<UsuarioResponse> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioResponse::from)
                .toList();
    }

    public Optional<UsuarioResponse> buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email).map(UsuarioResponse::from);
    }

    public boolean testarConexaoEmail() {
        if (mailSender.isEmpty()) return false;
        // instanceof pattern matching — evita ClassCastException com mocks/proxies
        if (!(mailSender.get() instanceof JavaMailSenderImpl impl)) return false;
        try {
            impl.testConnection();
            return true;
        } catch (Exception e) {
            log.warn("Teste de conexão SMTP falhou: {}", e.getMessage());
            return false;
        }
    }

    @Transactional
    public void excluir(Long id, String emailAtual) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));
        if (usuario.getEmail().equalsIgnoreCase(emailAtual)) {
            throw new IllegalArgumentException("Não é possível excluir o próprio usuário");
        }
        usuarioRepository.delete(usuario);
    }

    // ── Helpers internos ──────────────────────────────────────────────────────────────

    /** Adiciona o token na blacklist Redis pelo tempo restante de validade. */
    private void blacklistToken(String token) {
        try {
            long ttl = jwtService.getRemainingValiditySeconds(token);
            if (ttl > 0) {
                redisTemplate.opsForValue().set(
                    JwtAuthFilter.BLACKLIST_PREFIX + JwtAuthFilter.hashToken(token),
                    "1",
                    ttl,
                    TimeUnit.SECONDS
                );
            }
        } catch (Exception e) {
            log.warn("Falha ao blacklistar token: {}", e.getMessage());
        }
    }

    /** Rate limiting via Redis. Lança 429 após maxAttempts dentro da janela windowMinutes. */
    private void checkRateLimit(String key, int maxAttempts, long windowMinutes) {
        try {
            String fullKey = RATE_PREFIX + key;
            Long count = redisTemplate.opsForValue().increment(fullKey);
            if (count != null && count == 1) {
                redisTemplate.expire(fullKey, windowMinutes, TimeUnit.MINUTES);
            }
            if (count != null && count > maxAttempts) {
                throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Muitas tentativas. Aguarde " + windowMinutes + " minutos antes de tentar novamente."
                );
            }
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Rate limiter indisponível: {}", e.getMessage());
            // fail-open: não bloqueia se Redis estiver fora
        }
    }
}

