"""Serviço OCR para extração de placas veiculares via Google Gemini."""
import os
from fastapi import FastAPI, UploadFile, File, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from dotenv import load_dotenv
import google.generativeai as genai
from PIL import Image
import io

# Carrega variáveis de ambiente
load_dotenv()

# Configuração Gemini
# O arquivo .env deve conter GOOGLE_API_KEY
genai.configure(api_key=os.getenv("GOOGLE_API_KEY"))
model = genai.GenerativeModel('gemini-2.0-flash-lite')

app = FastAPI(title="Portaria Web - OCR Service")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

@app.get("/")
async def health_check():
    """Retorna o status do serviço."""
    return {"status": "online", "service": "ocr-service"}

@app.post("/v1/ocr/placa")
async def extract_plate(file: UploadFile = File(...)):
    """
    Recebe uma imagem e utiliza o Google Gemini para extrair o texto da placa.
    """
    try:
        # Lê o conteúdo da imagem
        contents = await file.read()
        image = Image.open(io.BytesIO(contents))

        # Prompt para o Gemini
        prompt = (
            "Identifique a placa do veículo nesta imagem. "
            "Retorne apenas os caracteres da placa (letras e números), "
            "sem espaços ou pontuação. Se não houver placa, retorne 'NAO_DETECTADA'."
        )

        # Chamada ao Gemini
        response = model.generate_content([prompt, image])

        plate_text = response.text.strip().upper()

        return {
            "placa": plate_text,
            "confianca": "alta",
            "processado_por": "gemini-2.0-flash-lite"
        }

    except Exception as e:
        print(f"Erro no processamento: {e}")
        raise HTTPException(status_code=500, detail=str(e)) from e

if __name__ == "__main__":
    import uvicorn
    port = int(os.getenv("PORT", "8001"))
    host = os.getenv("HOST", "0.0.0.0")
    uvicorn.run(app, host=host, port=port)
