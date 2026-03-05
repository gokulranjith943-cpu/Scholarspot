/**
 * ScholarSpot AI Chatbot
 * Integrates with backend LLM API with local fallback
 */
function toggleChatbot() {
    const w = document.getElementById('chatbotWindow');
    w.classList.toggle('open');
}

async function sendChat() {
    const input = document.getElementById('chatInput');
    const msg = input.value.trim();
    if (!msg) return;
    input.value = '';

    const container = document.getElementById('chatMessages');
    // User message
    const userDiv = document.createElement('div');
    userDiv.className = 'chat-message user';
    userDiv.textContent = msg;
    container.appendChild(userDiv);
    container.scrollTop = container.scrollHeight;

    // Bot typing indicator
    const typing = document.createElement('div');
    typing.className = 'chat-message bot';
    typing.innerHTML = '<i class="fas fa-circle-notch fa-spin"></i> Thinking...';
    container.appendChild(typing);
    container.scrollTop = container.scrollHeight;

    try {
        const res = await API.post('/api/chatbot/ask', { message: msg });
        typing.textContent = res.reply;
    } catch (e) {
        // Local fallback responses
        typing.textContent = getLocalResponse(msg);
    }
    container.scrollTop = container.scrollHeight;
}

function getLocalResponse(msg) {
    const lower = msg.toLowerCase();
    if (lower.includes('eligib')) return 'Eligibility depends on your GPA, income, category, and course. Go to the Scholarships page and click "Check Eligibility" on any scholarship to get an AI-powered eligibility assessment.';
    if (lower.includes('apply') || lower.includes('application')) return 'To apply: 1) Complete your profile, 2) Upload required documents for OCR verification, 3) Go to Scholarships page, 4) Click "Apply Now" on matching scholarships. AI will verify your eligibility automatically.';
    if (lower.includes('document') || lower.includes('upload') || lower.includes('ocr')) return 'Upload documents on the Documents page. Our Tesseract OCR engine extracts text, verifies content, and checks for discrepancies. Supported formats: PDF, JPG, PNG (max 10MB).';
    if (lower.includes('deadline')) return 'Check the Scholarships page for deadline information. You\'ll also receive notification alerts when deadlines are approaching. Currently, 3 scholarships close within the next 30 days.';
    if (lower.includes('recommend') || lower.includes('match')) return 'Our AI uses Random Forest and Collaborative Filtering to match you with scholarships. Your match percentage, ranking score, and selection probability are shown on each scholarship card.';
    if (lower.includes('status') || lower.includes('track')) return 'Track your application status on the Dashboard. You\'ll see all submitted applications with their current status: Submitted, Under Review, Approved, or Rejected.';
    if (lower.includes('income') || lower.includes('financial')) return 'Income criteria vary by scholarship. Some require annual family income below ₹2.5L, others up to ₹8L. Update your income in Profile for accurate matching.';
    if (lower.includes('hello') || lower.includes('hi') || lower.includes('hey')) return 'Hello! 👋 I\'m ScholarBot. I can help you with scholarship eligibility, application guidance, document requirements, and more. What would you like to know?';
    if (lower.includes('thank')) return 'You\'re welcome! 😊 Feel free to ask if you have more questions about scholarships or the application process.';
    return 'I can help with: eligibility questions, application process, document requirements, deadlines, and scholarship recommendations. Try asking about any of these topics!';
}
