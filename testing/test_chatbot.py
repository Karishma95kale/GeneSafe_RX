# test_chatbot.py – Simple script to test the OpenAI API using the same model as ChatbotProxyServlet
# Project: GeneSafeRx_Master
# Location: testing/ folder (does not affect the main application)

import os
import sys
import json

try:
    import requests
except ImportError:
    sys.stderr.write("Error: The 'requests' library is required. Install it with 'pip install requests' and retry.\n")
    sys.exit(1)

API_ENDPOINT = "https://api.openai.com/v1/chat/completions"
MODEL = "gpt-3.5-turbo"  # Same model as configured in ChatbotProxyServlet.java

def get_api_key():
    """Retrieve the OpenAI API key from the environment variable.
    Returns the key string or raises RuntimeError if missing.
    """
    api_key = os.getenv("CHATBOT_API_KEY")
    if not api_key:
        raise RuntimeError("CHATBOT_API_KEY environment variable is not set.")
    return api_key

def build_payload(message: str) -> dict:
    """Construct the JSON payload expected by the OpenAI chat completions endpoint.
    Mirrors the format used in ChatbotProxyServlet.
    """
    return {
        "model": MODEL,
        "messages": [{"role": "user", "content": message}]
    }

def call_openai(message: str) -> str:
    api_key = get_api_key()
    payload = build_payload(message)
    headers = {
        "Content-Type": "application/json",
        "Authorization": f"Bearer {api_key}"
    }
    try:
        response = requests.post(API_ENDPOINT, headers=headers, json=payload, timeout=15)
    except requests.exceptions.RequestException as e:
        raise RuntimeError(f"Network error while contacting OpenAI: {e}")

    if response.status_code != 200:
        # Try to extract error details from OpenAI response
        try:
            err_detail = response.json().get("error", {}).get("message", response.text)
        except Exception:
            err_detail = response.text
        raise RuntimeError(f"OpenAI API returned status {response.status_code}: {err_detail}")

    try:
        data = response.json()
        # Extract the assistant's reply (matches servlet's expectation)
        content = data.get("choices", [{}])[0].get("message", {}).get("content")
        if content is None:
            raise RuntimeError("Unexpected response format – 'content' not found.")
        return content.strip()
    except (ValueError, KeyError) as e:
        raise RuntimeError(f"Failed to parse OpenAI response: {e}")

if __name__ == "__main__":
    test_message = "Explain what GeneSafeRx is in two sentences."
    try:
        reply = call_openai(test_message)
        print(reply)
    except RuntimeError as err:
        sys.stderr.write(f"Error: {err}\n")
        sys.exit(1)
