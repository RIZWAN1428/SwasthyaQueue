import os
import httpx
from dotenv import load_dotenv
from langchain_core.tools import tool


load_dotenv()

BACKEND_URL = os.getenv("BACKEND_URL", "http://localhost:8080")

@tool
#The docstring (the triple-quoted text) is super important — the LLM reads it to decide WHEN to use this tool
def check_queue(department_name: str) -> str :
    """Check how many patients are currently waiting in a specific department.
    Use this when a patient asks about wait time, queue length, or how long they will wait."""

    try:
        #httpx — like requests but works with async. It calls your Spring Boot API to get real data
        response = httpx.get(f"{BACKEND_URL}/api/queue/active")
        response.raise_for_status()
        tokens = response.json()

        # filter tokens for this department
        waiting = [t for t in tokens if t.get("departmentName", "").lower() == department_name.lower()
                   and t.get("status") == "WAITING"]

        return f"Department: {department_name}, Patients waiting: {len(waiting)}"

    except Exception as e:
        return f"Could not check queue: {str(e)}"
#this is LangChain's decorator. It turns a normal Python function into a "tool" the LLM can use.
@tool
def list_departments() -> str:
    """List all available departments in the hospital.
    Use this when a patient asks what departments exist or where they can go."""

    try:
        response = httpx.get(f"{BACKEND_URL}/api/departments")
        response.raise_for_status()
        departments = response.json()

        names = [d["name"] for d in departments]
        return f"Available departments: {', '.join(names)}"

    except Exception as e:
        return f"Could not fetch departments: {str(e)}"