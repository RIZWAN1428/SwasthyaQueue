import os

import psycopg2
from sentence_transformers import SentenceTransformer

#Internal-use convention
_model = SentenceTransformer("all-MiniLM-L6-v2")

DB_URL = os.getenv("DATABASE_URL", "postgresql://postgres:postgres@127.0.0.1:5432/swasthyaqueue")

#splits the extracted text at line breaks, grouping lines until a chunk reaches about 500 characters.
def chunk_text(text:str, max_chars: int = 500) -> list[str] :
    lines = text.split("\n")
    chunks = []
    current = []
    length = 0

    for line in lines:
        if length + len(line) > max_chars and current:
            chunks.append("\n".join(current))
            current = []
            length = 0
        current.append(line)
        length += len(line) + 1

    if current:
        chunks.append("\n".join(current))

    return chunks

#convert into numbers(vectors) and store
def embed_and_store(document_id: int, hospital_id: int, patient_id: int, text: str):
    chunks = chunk_text(text)
    if not chunks:
        return 0

    embeddings = _model.encode(chunks).tolist()

    #connection(conn), that connect python to postrges db.
    conn = psycopg2.connect(DB_URL)

    try:
        with conn.cursor() as cur:
            cur.execute("DELETE FROM document_chunks WHERE document_id = %s", (document_id,))
            for i, (chunk, emb) in enumerate(zip(chunks, embeddings)):
                cur.execute(
                    "INSERT INTO document_chunks (document_id, hospital_id, patient_id, chunk_index, chunk_text, embedding) "
                    "VALUES (%s, %s, %s, %s, %s, %s)",
                    (document_id, hospital_id, patient_id, i, chunk, str(emb)),
                )
        conn.commit()
    finally:
        conn.close()

    return len(chunks)

#Convert question into vector (384 numbers) to search and return top 3
def search(hospital_id: int, patient_id: int, question: str, top_k: int = 3) -> list[dict]:
    q_embedding = _model.encode(question).tolist()

    conn = psycopg2.connect(DB_URL)
    try:
        with conn.cursor() as cur:
            cur.execute(
                "SELECT chunk_text, document_id, chunk_index, "
                "       1 - (embedding <=> %s::vector) AS similarity "
                "FROM document_chunks "
                "WHERE hospital_id = %s AND patient_id = %s "
                "ORDER BY embedding <=> %s::vector "
                "LIMIT %s",
                (str(q_embedding), hospital_id, patient_id, str(q_embedding), top_k),
            )
            rows = cur.fetchall()
    finally:
        conn.close()

    return[
        {"text": r[0], "document_id": r[1], "chunk_index": r[2], "similarity": round(r[3], 4)}
        for r in rows
    ]