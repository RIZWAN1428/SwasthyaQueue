from rag import search
from generate import answer

for q in ["is the sugar normal?", "what did the doctor advise?"]:
    chunks = search(1, 1, q)
    print(f"Q: {q}")
    print(f"A: {answer(q, chunks)}")
    print()
    