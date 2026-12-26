from fastapi import FastAPI, File, HTTPException, UploadFile, Request
from fastapi.concurrency import run_in_threadpool
from pydantic import BaseModel
from generate import answer
import generate
from chatbot import assistant
from langchain_core.messages import HumanMessage, AIMessage
from fastapi.middleware.cors import CORSMiddleware

#The OCR and embedding models are large, so they load on first use.
#Chat and triage can then run on a small server without them.
def extract_pages(data, name):
    from extract import extract_pages as run
    return run(data, name)

def embed_and_store(*args):
    from rag import embed_and_store as run
    return run(*args)

def search(*args):
    from rag import search as run
    return run(*args)

app = FastAPI(title="SwasthyaQueue OCR Service") #it creates the web application, the python counterpart for spring app.

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)

ALLOWED_EXTENSIONS = (".pdf", ".png", ".jpg", ".jpeg")
MAX_BYTES = 10 * 1024 * 1024  #10MB

@app.get("/health") #it is like @GetMapping...just kind of monitoring tool
def health():
    return{"status": "ok"}

@app.post("/extract") #It is like @PostMapping
#UploadFile = File(...): FastAPI’s way of saying “this endpoint receives an uploaded file”.
async def extract(file: UploadFile = File(...)):
    name = file.filename or ""
    if not name.lower().endswith(ALLOWED_EXTENSIONS):
        #it is kind of global excepion handler
        raise HTTPException(status_code=400, detail="Only PDF, PNG and JPG files are supported.")
    #below line means:- while the file is being received, the server may serve other requests meanwhile.
    data = await file.read()
    if not data:
        raise HTTPException(status_code=400, detail="The file is empty.")
    if len(data) > MAX_BYTES:
        raise HTTPException(status_code=413, detail="The file is larger than 10 MB.")

    try:
        #OCR is slow, CPU-heavy work, and running it directly inside an async function would freeze the whole server.
        pages = await run_in_threadpool(extract_pages, data, name)
    except Exception:
        raise HTTPException(status_code=422, detail="Could not read this file. It may be damaged.")

    return {"filename": name, "pages": pages}

class EmbedRequest(BaseModel):
    document_id: int
    hospital_id: int
    patient_id: int
    text: str

class SearchRequest(BaseModel):
    hospital_id: int
    patient_id: int
    question: str
    top_k: int = 3

class ChatRequest(BaseModel):
    message: str


class AskRequest(BaseModel):
    hospital_id: int
    patient_id: int
    question: str


@app.post("/embed")
async def embed(req: EmbedRequest):
    count = await run_in_threadpool(
        embed_and_store, req.document_id, req.hospital_id, req.patient_id, req.text
    )
    return {"document_id": req.document_id, "chunks_stored":count}

@app.post("/search")
async def search_docs(req: SearchRequest):
    results = await run_in_threadpool(
        search, req.hospital_id, req.patient_id, req.question, req.top_k
    )
    return {"question": req.question, "results": results}


@app.post("/ask")
async def ask(req: AskRequest):
    chunks = await run_in_threadpool(search, req.hospital_id, req.patient_id, req.question)
    reply = await run_in_threadpool(answer, req.question, chunks)
    return {"question": req.question, "answer": reply, "sources": chunks}

@app.post("/triage")
async def triage(request: Request):
    body = await request.json()
    symptoms = body["symptoms"]
    departments = body["departments"]

    result = await run_in_threadpool(generate.triage, symptoms, departments)
    return result

@app.post("/chat")
async def chat(req: ChatRequest):
    result = await run_in_threadpool(
        assistant.invoke,
        {"messages": [HumanMessage(content=req.message)]}
    )

    #get the last AI message (Final AI reply)
    ai_messages = [m for m in result["messages"] if isinstance(m, AIMessage) and m.content and not m.tool_calls]
    reply = ai_messages[-1].content if ai_messages else "I couldn't process that."

    return {"reply": reply}

