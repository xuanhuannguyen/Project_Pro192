

from flask import Flask, request, jsonify, session
from library_service import get_all_library_data, ask_ai_with_context, run_email_agent
import os
import re 

app = Flask(__name__)
app.secret_key = os.getenv('FLASK_SECRET_KEY', 'a-very-strong-secret-key-for-development')

print("SERVER: Đang khởi động và tải dữ liệu thư viện...")
LIBRARY_DATA_CONTEXT = get_all_library_data()
if LIBRARY_DATA_CONTEXT:
    print("SERVER: Tải dữ liệu thành công. Server đã sẵn sàng tại http://localhost:5000")
else:
    print("SERVER ERROR: Không thể tải dữ liệu.")

@app.route('/chat', methods=['POST'])
def handle_chat():
    user_data = request.get_json()
    if not user_data or 'question' not in user_data:
        return jsonify({"reply": "Lỗi: Yêu cầu không hợp lệ."}), 400

    user_question = user_data['question'].lower()
    chat_history = session.get('chat_history', [])


    if re.search(r'nhắc nhở|gửi mail|gửi email|gửi danh sách', user_question):
        
        print(f"SERVER: Phát hiện lệnh đặc biệt: '{user_question}'. Kích hoạt agent gửi mail...")
        

        report = run_email_agent()

        bot_response = report.get("message", "Tác vụ đã được thực thi.")
    else:

        if not LIBRARY_DATA_CONTEXT:
            return jsonify({"reply": "Lỗi: Dữ liệu thư viện chưa sẵn sàng."}), 500
        

        bot_response = ask_ai_with_context(LIBRARY_DATA_CONTEXT, chat_history, user_question)
    
    # --- CẬP NHẬT LỊCH SỬ SESSION ---
    chat_history.append({"role": "user", "parts": [user_question]})
    chat_history.append({"role": "model", "parts": [bot_response]})
    
    # Giới hạn lịch sử ở 20 cặp hỏi-đáp gần nhất (40 mục)
    if len(chat_history) > 40:
        chat_history = chat_history[-40:]
        
    session['chat_history'] = chat_history

    return jsonify({"reply": bot_response})

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=False)