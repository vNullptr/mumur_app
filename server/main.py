import base64
import binascii

from fastapi import FastAPI, HTTPException
from pydantic import BaseModel

from analyser import Analysis, analyse

app = FastAPI()


class AnalysisRequest(BaseModel):
    audio: str = ""
    mime_type: str = "audio/m4a"


@app.get("/sante")
def health():
    return {"statut": "ok"}


@app.post("/analyses", response_model=Analysis)
def create_analysis(request: AnalysisRequest):
    audio = decode_audio(request.audio)
    try:
        return analyse(audio, request.mime_type)
    except Exception as error:
        raise HTTPException(status_code=502, detail="Analyse impossible") from error


def decode_audio(encoded: str) -> bytes:
    if not encoded:
        raise HTTPException(status_code=400, detail="Audio manquant")
    try:
        audio = base64.b64decode(encoded, validate=True)
    except binascii.Error as error:
        raise HTTPException(status_code=400, detail="Audio invalide") from error
    if not audio:
        raise HTTPException(status_code=400, detail="Audio manquant")
    return audio
