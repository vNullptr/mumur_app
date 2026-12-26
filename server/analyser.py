import os
from typing import Literal

from dotenv import load_dotenv
from google import genai
from google.genai import types
from pydantic import BaseModel

MODEL = "gemini-3.5-flash-lite"

INSTRUCTIONS = (
    "Voici une note vocale, le plus souvent en français, parfois avec des mots anglais ou techniques. "
    "Transcris exactement ce qui est dit, dans la langue parlée, sans traduire, corriger ni reformuler. "
    "Garde les hésitations et les répétitions, et écris le français avec ses accents et sa ponctuation. "
    "Puis, en français : donne un titre de 6 mots maximum, choisis la catégorie la plus adaptée, "
    "écris un résumé de 2 à 3 phrases et liste 2 à 5 points clés courts. N'invente rien. "
    "Si l'audio est vide ou inaudible, laisse la transcription et le résumé vides."
)

load_dotenv()


class Analysis(BaseModel):
    titre: str
    categorie: Literal["Cours", "Réunion", "Idée", "Personnel"]
    resume: str
    points_cles: list[str]
    transcription: str


def analyse(audio: bytes, mime_type: str) -> Analysis:
    client = genai.Client(api_key=os.getenv("GEMINI_API_KEY"))
    response = client.models.generate_content(
        model=MODEL,
        contents=[types.Part.from_bytes(data=audio, mime_type=mime_type), INSTRUCTIONS],
        config=types.GenerateContentConfig(
            response_mime_type="application/json",
            response_schema=Analysis,
        ),
    )
    if not isinstance(response.parsed, Analysis):
        raise ValueError("Réponse inutilisable")
    return response.parsed
