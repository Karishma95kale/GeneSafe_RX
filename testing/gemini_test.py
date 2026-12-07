# gemini_test.py – Simple script to test Google Gemini API using the same model as ChatbotProxyServlet
# Project: GeneSafeRx_Master
# Location: testing/ folder (independent of the web app)

import os
import sys
import json

try:
    import requests
except ImportError:
    sys.stderr.write("Error: The 'requests' library is required. Install it with 'pip install requests' and retry.\n")
    sys.exit(1)

API_ENDPOINT_TEMPLATE = "https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent"
MODEL = "gemini-3.8-flash"  # Gemini Flash model used in the servlet

def get_api_key():
    """Retrieve the Gemini API key from the environment variable.
    Returns the key string or raises RuntimeError if missing.
    """
    api_key = os.getenv("GEMINI_API_KEY")
    if not api_key:
        raise RuntimeError("GEMINI_API_KEY environment variable is not set.")
    return api_key

def build_payload(message: str) -> dict:
    """Construct the JSON payload for Gemini's generateContent endpoint.
    Mirrors the format used in ChatbotProxyServlet.
    """
    return {
        "contents": [{
            "role": "user",
            "parts": [{"text": message}]
        }]
    }

def call_gemini(message: str) -> str:
    api_key = get_api_key()
    endpoint = API_ENDPOINT_TEMPLATE.format(model=MODEL)
    payload = build_payload(message)
    headers = {
        "Content-Type": "application/json",
        "x-goog-api-key": api_key
    }
    # Handle specific HTTP error codes
    if response.status_code in (400, 401, 403, 429):
        try:
            err_detail = response.json().get("error", {}).get("message", response.text)
        except Exception:
            err_detail = response.text
        raise RuntimeError(f"Gemini API returned status {response.status_code}: {err_detail}")

    if response.status_code != 200:
        # Try to extract error details from Gemini response
        try:
            err_detail = response.json().get("error", {}).get("message", response.text)
        except Exception:
            err_detail = response.text
        raise RuntimeError(f"Gemini API returned status {response.status_code}: {err_detail}")

    try:
        data = response.json()
        # Extract the generated text (candidates[0].content.parts[0].text)
        candidates = data.get("candidates", [])
        if not candidates:
            raise RuntimeError("No candidates returned in Gemini response.")
        parts = candidates[0].get("content", {}).get("parts", [])
        if not parts:
            raise RuntimeError("No content parts in Gemini response.")
        text = parts[0].get("text")
        if not text:
            raise RuntimeError("Gemini response missing text field.")
        return text.strip()
    except (ValueError, KeyError) as e:
        raise RuntimeError(f"Failed to parse Gemini response: {e}")

if __name__ == "__main__":
    test_message = "Explain what GeneSafeRx is in two sentences."
    try:
        reply = call_gemini(test_message)
        print(reply)
    except RuntimeError as err:
        sys.stderr.write(f"Error: {err}\n")
        sys.exit(1)
