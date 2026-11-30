from rag import embed_and_store, search, chunk_text

import psycopg2

conn = psycopg2.connect("postgresql://postgres:postgres@127.0.0.1:5432/swasthyaqueue")
cur = conn.cursor()
cur.execute("SELECT extracted_text FROM patient_documents WHERE id = 2")
text = cur.fetchone()[0]
conn.close()

chunks = chunk_text(text)
print(f"Text length: {len(text)}, Chunks: {len(chunks)}")
for i, c in enumerate(chunks):
    print(f"\n--- chunk {i} ({len(c)} chars) ---")
    print(c[:120])

count = embed_and_store(document_id=2, hospital_id=1, patient_id=1, text=text)
print(f"\nStored {count} chunks")

for q in ["what was the hemoglobin?", "is the sugar normal?", "what did the doctor advise?"]:
    print(f"\nQ: {q}")
    for hit in search(hospital_id=1, patient_id=1, question=q):
        print(f"  sim={hit['similarity']:.4f}  {hit['text'][:80]}")