// chatbot.js - Premium floating chatbot widget
const CHATBOT_ENDPOINT = (document.currentScript && document.currentScript.src)
    ? new URL('../chatbot', document.currentScript.src).toString()
    : 'chatbot';

// Create chatbot button and window DOM elements
function createChatbotElements() {
    // Button
    const btn = document.createElement('div');
    btn.className = 'chatbot-button';
    btn.innerHTML = '<img src="img/chatbot_icon.png" alt="Chat" />'; // placeholder icon
    document.body.appendChild(btn);

    // Window
    const win = document.createElement('div');
    win.className = 'chatbot-window';
    win.innerHTML = `
        <div class="chatbot-header">GeneSafeRx AI Assistant</div>
        <div class="chatbot-messages" id="chatbot-messages"></div>
        <div class="chatbot-loading" id="chatbot-loading">Thinking...</div>
        <div class="chatbot-input">
            <textarea id="chatbot-input" rows="1" placeholder="Ask a question…"></textarea>
            <button id="chatbot-send">Send</button>
        </div>`;
    document.body.appendChild(win);

    // Event listeners
    btn.addEventListener('click', () => win.classList.toggle('open'));
    document.getElementById('chatbot-send').addEventListener('click', sendMessage);
    document.getElementById('chatbot-input').addEventListener('keydown', (e) => {
        if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); sendMessage(); }
    });
}

function appendInlineFormatted(parent, text) {
    const parts = text.split(/(\*\*[^*]+\*\*)/g);
    for (const part of parts) {
        if (part.startsWith('**') && part.endsWith('**') && part.length > 4) {
            const strong = document.createElement('strong');
            strong.textContent = part.slice(2, -2);
            parent.appendChild(strong);
        } else if (part) {
            parent.appendChild(document.createTextNode(part));
        }
    }
}

function renderFormattedContent(container, text) {
    const lines = String(text || '').replace(/\r\n/g, '\n').split('\n');
    let listEl = null;
    let listType = null;

    const flushList = () => {
        if (listEl) {
            container.appendChild(listEl);
            listEl = null;
            listType = null;
        }
    };

    for (const rawLine of lines) {
        const line = rawLine.trim();
        if (!line) {
            flushList();
            continue;
        }

        const headingMatch = line.match(/^#{1,4}\s+(.+)$/);
        const boldHeadingMatch = line.match(/^\*\*([^*]+)\*\*:?$/);
        if (headingMatch || boldHeadingMatch) {
            flushList();
            const h = document.createElement('div');
            h.className = 'chatbot-section-title';
            h.textContent = (headingMatch ? headingMatch[1] : boldHeadingMatch[1]).replace(/\*\*/g, '').trim();
            container.appendChild(h);
            continue;
        }

        const bulletMatch = line.match(/^(?:[-*•])\s+(.+)$/);
        if (bulletMatch) {
            if (listType !== 'ul') {
                flushList();
                listEl = document.createElement('ul');
                listEl.className = 'chatbot-list';
                listType = 'ul';
            }
            const li = document.createElement('li');
            appendInlineFormatted(li, bulletMatch[1]);
            listEl.appendChild(li);
            continue;
        }

        const numMatch = line.match(/^\d+[.)]\s+(.+)$/);
        if (numMatch) {
            if (listType !== 'ol') {
                flushList();
                listEl = document.createElement('ol');
                listEl.className = 'chatbot-list';
                listType = 'ol';
            }
            const li = document.createElement('li');
            appendInlineFormatted(li, numMatch[1]);
            listEl.appendChild(li);
            continue;
        }

        flushList();
        const p = document.createElement('p');
        p.className = 'chatbot-paragraph';
        appendInlineFormatted(p, line);
        container.appendChild(p);
    }
    flushList();
}

function appendMessage(content, type) {
    const container = document.getElementById('chatbot-messages');
    const msg = document.createElement('div');
    msg.className = `chatbot-message ${type}`;
    if (type === 'bot') {
        renderFormattedContent(msg, content);
    } else {
        msg.textContent = content;
    }
    container.appendChild(msg);
    container.scrollTop = container.scrollHeight;
}

async function sendMessage() {
    const textarea = document.getElementById('chatbot-input');
    const loadingEl = document.getElementById('chatbot-loading');
    const userMsg = textarea.value.trim();
    if (!userMsg) return;
    textarea.value = '';
    appendMessage(userMsg, 'user');
    if (loadingEl) loadingEl.classList.add('visible');

    try {
        const resp = await fetch(CHATBOT_ENDPOINT, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ message: userMsg })
        });
        if (resp.status === 401 || (resp.redirected && resp.url && resp.url.includes('login.jsp'))) {
            appendMessage('Please sign in as a doctor to use the AI Assistant.', 'bot');
            return;
        }
        const raw = await resp.text();
        let data;
        try {
            data = JSON.parse(raw);
        } catch (e) {
            throw new Error('Unexpected server response (HTTP ' + resp.status + ').');
        }
        if (!resp.ok) {
            const errMsg = (typeof data.error === 'string' ? data.error : data.error && data.error.message) || ('HTTP ' + resp.status);
            throw new Error(errMsg);
        }
        // OpenAI response format: { choices: [{ message: { content: "..." } }] }
        const botReply = (data.choices && data.choices[0] && data.choices[0].message && data.choices[0].message.content) || data.error || 'Sorry, I could not process your request.';
        appendMessage(botReply, 'bot');
    } catch (err) {
        console.error('Chatbot error:', err);
        appendMessage('Error: ' + (err && err.message ? err.message : 'unable to get a response.'), 'bot');
    } finally {
        if (loadingEl) loadingEl.classList.remove('visible');
    }
}

// Initialize on page load
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', createChatbotElements);
} else {
    createChatbotElements();
}
