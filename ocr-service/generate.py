import os

from dotenv import load_dotenv
from groq import Groq

#reads ocr-service/.env
load_dotenv()

#connects to Groq's API, loaded once at startup
_client = Groq(api_key=os.getenv("GROQ_API_KEY"))
MODEL = "qwen/qwen3.8-27b"

SYSTEM_PROMPT = """You are a medical document assistant for hospital staff.
You answer questions using ONLY the document passages provided below.
Rules:
- If the answer is in the passages, give it clearly and briefly.
- Mention which document and page the answer came from.
- If the answer is NOT in the passages, say "I could not find this in the patient's documents."
- Never guess or add medical knowledge beyond what the passages say."""

#builds a prompt with the retrieved passages numbered, sends it to Groq, returns the text.
def answer(question: str, chunks: list[dict]) ->  str:
    if not chunks:
        return "No documents found for this patient."

    passages = ""
    for i, chunk in enumerate(chunks, 1):
        passages += f"\n--- Passage {i} (document {chunk['document_id']}, chunk {chunk['chunk_index']}) ---\n"
        passages += chunk["text"] + "\n"

    response = _client.chat.completions.create(
        model=MODEL,
        messages = [
            {"role": "system", "content": SYSTEM_PROMPT},
            {"role": "user", "content": f"Passages:\n{passages}\n\nQuestion: {question}"},
        ],
        #low means less creative, more factual.
        temperature=0.2,
        #caps the answer length.
        max_tokens=300,
    )

    return response.choices[0].message.content


#triage
def triage(symptoms: str, departments: list[str]):
    dept_list = ", ".join(departments)

    response = _client.chat.completions.create(
        model=MODEL,
        messages=[
            {
                "role": "system",
                "content": (
                    "You are a hospital triage assistant. "
                    "Given a patient's symptoms and a list of available departments, "
                    "suggest the most appropriate department and a severity score from 1 to 5. "
                    "1 = mild (routine checkup), 5 = critical (life-threatening). "
                    "Respond ONLY in this JSON format, no other text:\n"
                    '{"department": "department name", "severity": number, "reason": "one line explanation"}'
                )
            },
            {
                "role": "user",
                "content": f"Symptoms: {symptoms}\nAvailable departments: {dept_list}"
            }
        ],
        temperature = 0.2

    )

    import json
    text = response.choices[0].message.content.strip()
    # Handle potential markdown code blocks
    if text.startswith("```"):
        text = text.split("\n", 1)[1].rsplit("```", 1)[0].strip()
    return json.loads(text)

