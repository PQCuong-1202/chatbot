// File: src/main/resources/static/js/chat.js
class ChatHandler {
    constructor(studentId, studentName) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.messagesContainer = document.getElementById('chatMessages');
        this.inputField = document.getElementById('messageInput');
        this.isStreaming = false;
        this.init();
    }

    init() {
        this.setupEventListeners();
        this.scrollToBottom();
    }

    setupEventListeners() {
        // Enter key to send message
        this.inputField.addEventListener('keypress', (e) => {
            if (e.key === 'Enter' && !e.shiftKey) {
                e.preventDefault();
                this.sendMessage();
            }
        });

        // Auto-grow input (optional)
        this.inputField.addEventListener('input', () => {
            this.inputField.style.height = 'auto';
            this.inputField.style.height = Math.min(this.inputField.scrollHeight, 120) + 'px';
        });
    }

    async sendMessage() {
        const message = this.inputField.value.trim();
        if (!message || this.isStreaming) return;

        // Add user message to chat
        this.addMessage('user', message);
        this.inputField.value = '';
        this.inputField.style.height = 'auto';

        // Show typing indicator
        const typingIndicator = this.showTypingIndicator();

        try {
            this.isStreaming = true;

            // Send to backend
            const response = await fetch('/api/chat/send', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({
                    message: message,
                    studentId: this.studentId
                })
            });

            const data = await response.json();

            // Remove typing indicator
            typingIndicator.remove();

            if (response.ok) {
                // Add bot response
                this.addMessage('bot', data.message);
            } else {
                this.addMessage('bot', '❌ Lỗi: ' + (data.message || 'Không thể xử lý yêu cầu'));
            }

        } catch (error) {
            console.error('Error:', error);
            typingIndicator.remove();
            this.addMessage('bot', '❌ Lỗi kết nối. Vui lòng kiểm tra lại mạng và thử lại!');
        } finally {
            this.isStreaming = false;
        }
    }

    addMessage(sender, content) {
        const messageDiv = document.createElement('div');
        messageDiv.className = `message ${sender}`;

        const time = new Date().toLocaleTimeString('vi-VN', {
            hour: '2-digit',
            minute: '2-digit'
        });

        messageDiv.innerHTML = `
            <div class="avatar">
                <i class="fas fa-${sender === 'bot' ? 'robot' : 'user'}"></i>
            </div>
            <div class="message-content">
                <div class="message-text">${this.formatMessage(content)}</div>
                <div class="message-time">${time}</div>
            </div>
        `;

        this.messagesContainer.appendChild(messageDiv);
        this.scrollToBottom();
    }

    showTypingIndicator() {
        const typingDiv = document.createElement('div');
        typingDiv.className = 'message bot typing';
        typingDiv.innerHTML = `
            <div class="avatar">
                <i class="fas fa-robot"></i>
            </div>
            <div class="message-content">
                <div class="typing-indicator">
                    <span></span>
                    <span></span>
                    <span></span>
                </div>
            </div>
        `;

        this.messagesContainer.appendChild(typingDiv);
        this.scrollToBottom();
        return typingDiv;
    }

    formatMessage(content) {
        // Convert markdown-like formatting and emojis
        return content
            .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
            .replace(/\*(.*?)\*/g, '<em>$1</em>')
            .replace(/`(.*?)`/g, '<code>$1</code>')
            .replace(/\n/g, '<br>')
            // Emojis
            .replace(/✅/g, '<span class="emoji">✅</span>')
            .replace(/❌/g, '<span class="emoji">❌</span>')
            .replace(/📚/g, '<span class="emoji">📚</span>')
            .replace(/📊/g, '<span class="emoji">📊</span>')
            .replace(/📅/g, '<span class="emoji">📅</span>')
            .replace(/💡/g, '<span class="emoji">💡</span>')
            .replace(/⚠️/g, '<span class="emoji">⚠️</span>')
            .replace(/🔗/g, '<span class="emoji">🔗</span>')
            .replace(/🎯/g, '<span class="emoji">🎯</span>')
            .replace(/📈/g, '<span class="emoji">📈</span>')
            .replace(/📋/g, '<span class="emoji">📋</span>')
            .replace(/🔍/g, '<span class="emoji">🔍</span>')
            .replace(/👋/g, '<span class="emoji">👋</span>')
            .replace(/🎉/g, '<span class="emoji">🎉</span>')
            .replace(/🎓/g, '<span class="emoji">🎓</span>')
            .replace(/👍/g, '<span class="emoji">👍</span>')
            .replace(/💪/g, '<span class="emoji">💪</span>')
            .replace(/😊/g, '<span class="emoji">😊</span>')
            .replace(/😃/g, '<span class="emoji">😃</span>');
    }

    scrollToBottom() {
        this.messagesContainer.scrollTop = this.messagesContainer.scrollHeight;
    }

    // Helper method to send quick questions
    sendQuickQuestion(question) {
        this.inputField.value = question;
        this.sendMessage();
    }
}

// Initialize chat when page loads
document.addEventListener('DOMContentLoaded', function() {
    // Check if we're on chat page
    if (document.getElementById('chatMessages')) {
        const studentId = document.body.getAttribute('data-student-id') ||
                         (typeof studentId !== 'undefined' ? studentId : 1);
        const studentName = document.body.getAttribute('data-student-name') ||
                           (typeof studentName !== 'undefined' ? studentName : 'Student');

        window.chatHandler = new ChatHandler(studentId, studentName);

        // Auto-focus input
        document.getElementById('messageInput').focus();
    }
});

// Utility function for file uploads
async function uploadExcelFile(file, studentId, type = 'student') {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('studentId', studentId);

    let url = '/api/upload/student-excel';
    if (type === 'schedule') {
        url = '/api/upload/schedule-excel';
    }

    try {
        const response = await fetch(url, {
            method: 'POST',
            body: formData
        });

        return await response.json();
    } catch (error) {
        console.error('Upload error:', error);
        return { success: false, message: 'Upload failed: ' + error.message };
    }
}

// Export for use in HTML
if (typeof window !== 'undefined') {
    window.ChatHandler = ChatHandler;
    window.uploadExcelFile = uploadExcelFile;
}