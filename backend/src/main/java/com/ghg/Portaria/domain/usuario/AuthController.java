package com.ghg.Portaria.domain.usuario;

import com.ghg.Portaria.domain.usuario.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Login e gestão de usuários")
public class AuthController {

    private final AuthService authService;

    // ── Auth ────────────────────────────────────────────────────────────────

    @PostMapping("/login")
    @Operation(summary = "Autentica um usuário e retorna access + refresh token")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renova o access token usando o refresh token")
    public ResponseEntity<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "Invalida a sessão do usuário")
    public ResponseEntity<Void> logout(
            HttpServletRequest request,
            @RequestBody(required = false) RefreshTokenRequest body) {
        String authHeader = request.getHeader("Authorization");
        String accessToken = (authHeader != null && authHeader.startsWith("Bearer "))
                ? authHeader.substring(7) : null;
        String refreshToken = (body != null) ? body.refreshToken() : null;
        authService.logout(accessToken, refreshToken);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    @Operation(summary = "Retorna os dados do usuário autenticado")
    public ResponseEntity<UsuarioResponse> me(@AuthenticationPrincipal UserDetails userDetails) {
        return authService.buscarPorEmail(userDetails.getUsername())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ── Recuperação de senha ────────────────────────────────────────────────

    @PostMapping("/forgot-password")
    @Operation(summary = "Solicita recuperação de senha via e-mail")
    public ResponseEntity<String> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        // Resposta genérica — não revela se o e-mail existe (OWASP A07)
        return ResponseEntity.ok("Se o e-mail existir no sistema, você receberá as instruções em breve.");
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Redefine a senha usando o código recebido por e-mail")
    public ResponseEntity<String> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok("Senha redefinida com sucesso.");
    }

    @GetMapping("/testar-email")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Testa a conectividade com o servidor SMTP configurado (somente ADMIN)")
    public ResponseEntity<String> testarEmail() {
        boolean ok = authService.testarConexaoEmail();
        if (ok) return ResponseEntity.ok("Conexão com servidor de e-mail estabelecida com sucesso.");
        return ResponseEntity.status(503).body("Servidor de e-mail não configurado ou inacessível.");
    }

    // ── Gerenciamento de usuários ────────────────────────────────────────────

    @PostMapping("/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cadastra um novo usuário (somente ADMIN)")
    public UsuarioResponse cadastrar(@Valid @RequestBody CadastroUsuarioRequest request) {
        return authService.cadastrar(request);
    }

    @GetMapping("/usuarios")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Lista todos os usuários (somente ADMIN)")
    public List<UsuarioResponse> listar() {
        return authService.listarTodos();
    }

    @DeleteMapping("/usuarios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Exclui um usuário (somente ADMIN)")
    public void excluir(@PathVariable Long id,
                        @AuthenticationPrincipal UserDetails userDetails) {
        authService.excluir(id, userDetails.getUsername());
    }
}


