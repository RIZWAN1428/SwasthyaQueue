import os
from dotenv import load_dotenv
from langchain_groq import ChatGroq
from langchain_core.messages import SystemMessage
from langgraph.graph import MessagesState, StateGraph, END
from langgraph.prebuilt import ToolNode

from tools import check_queue, list_departments

load_dotenv()

#Creates the Groq LLM
# --- 1. LLM setup ---
llm = ChatGroq(
    api_key=os.getenv("GROQ_API_KEY"),
    model="qwen/qwen3.8-27b",
    temperature=0.2,
)

#bind_tools(tools) tells the LLM "these tools exist, we can call them." This is how the LLM knows what's available
# --- 2. Give tools to LLM ---
tools = [check_queue, list_departments]
llm_with_tools = llm.bind_tools(tools)

#System prompt telling the LLM its personality and rules
# --- 3. System prompt ---
SYSTEM = SystemMessage(content="""You are SwasthyaQueue Assistant, a helpful hospital receptionist chatbot.
You help patients with:
- Checking wait times and queue status
- Finding the right department for their symptoms
- General hospital queries

Rules:
- Be polite, brief, and clear.
- Use the tools available to get real data. Don't guess.
- If you don't know something, say so honestly.
- Keep responses under 3 sentences.""")
#chatbot_node is the first node in our graph.
#It takes the conversation, adds the system prompt, and asks the LLM to respond
# --- 4. The chatbot node (LLM thinks here) ---
def chatbot_node(state: MessagesState):
    messages = [SYSTEM] + state["messages"]
    response = llm_with_tools.invoke(messages)
    return {"messages": [response]}

#should_continue checks: did the LLM want to call a tool? If yes → go to "tools" node. If no → END (reply to user)
# --- 5. Should we call a tool or end? ---
def should_continue(state: MessagesState):
    last_message = state["messages"][-1]
    if last_message.tool_calls:
        return "tools"
    return END

#Builds the graph:
# --- 6. Build the graph ---
graph = StateGraph(MessagesState)

graph.add_node("chatbot", chatbot_node)
graph.add_node("tools", ToolNode(tools))

graph.set_entry_point("chatbot")
graph.add_conditional_edges("chatbot", should_continue)
graph.add_edge("tools", "chatbot")

assistant = graph.compile()

