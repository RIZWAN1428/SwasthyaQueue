from rag import search
from generate import answer

question = "what was the hemoglobin?"
chunks = search(hospital_id=1, patient_id=1, question=question)

print("Retrieved chunks:", len(chunks))
print()

reply = answer(question, chunks)
print("Answer:", reply)

