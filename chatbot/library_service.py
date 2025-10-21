# filename: library_service.py
import os
import mysql.connector
import smtplib
import json
from mysql.connector import Error
from dotenv import load_dotenv
from datetime import date, timedelta
from email.mime.text import MIMEText
from email.mime.multipart import MIMEMultipart
import google.generativeai as genai



load_dotenv()

try:
    gemini_api_key = os.getenv('GEMINI_API_KEY')
    if not gemini_api_key:
        raise ValueError("GEMINI_API_KEY không được tìm thấy trong file .env")
    genai.configure(api_key=gemini_api_key)
    model = genai.GenerativeModel('gemini-1.5-flash')
    print("INFO: Cấu hình Gemini API thành công.")
except Exception as e:
    print(f"ERROR: Lỗi khi cấu hình Gemini API: {e}")
    model = None

def get_db_connection():
    """Hàm tiện ích để tạo và trả về một kết nối CSDL."""
    try:
        conn = mysql.connector.connect(
            host=os.getenv('DB_HOST'),
            user=os.getenv('DB_USER'),
            password=os.getenv('DB_PASSWORD'),
            database=os.getenv('DB_NAME'),
            charset='utf8mb4'
        )
        return conn
    except Error as e:
        print(f"ERROR: Không thể kết nối đến CSDL: {e}")
        return None



def get_all_library_data():
    """Tải tất cả dữ liệu thư viện để làm bối cảnh cho chatbot."""
    all_data = {}
    conn = get_db_connection()
    if not conn: return None
    try:
        with conn.cursor(dictionary=True) as cursor:
            cursor.execute("SELECT book_id, book_name, author, quantity FROM book_details")
            all_data['books'] = cursor.fetchall()
            cursor.execute("SELECT student_id, student_name, class FROM student_details")
            all_data['students'] = cursor.fetchall()
            cursor.execute("SELECT id, book_id, student_id, issue_date, due_date, status FROM issue_book_details")
            all_data['issues'] = cursor.fetchall()
        return all_data
    except Error as e:
        print(f"ERROR (Chatbot): Lỗi khi truy vấn CSDL: {e}")
        return None
    finally:
        if conn and conn.is_connected():
            conn.close()

def ask_ai_with_context(data_context, chat_history, user_question):
    """
    Gửi câu hỏi và toàn bộ bối cảnh đến AI với một PROMPT NÂNG CẤP
    để AI có thể trả lời các câu hỏi đa dạng.
    """
    if not model: return "Lỗi: Model AI chưa được khởi tạo."

    history_str = "\n".join([f"- {msg['role']}: {msg['parts'][0]}" for msg in chat_history])
    
    def date_converter(o):
        if isinstance(o, date): return o.isoformat()
    context_str = json.dumps(data_context, indent=2, default=date_converter)

    # --- PROMPT TỔNG QUÁT VÀ THÔNG MINH HƠN ---
    prompt = f"""
    ### VAI TRÒ VÀ MỤC TIÊU ###
    Bạn là một Chuyên viên Phân tích Dữ liệu chuyên về quản lý thư viện. Mục tiêu của bạn là cung cấp câu trả lời chính xác, sâu sắc và hữu ích cho người dùng dựa trên dữ liệu được cung cấp.

    ### KHẢ NĂNG CỦA BẠN ###
    - **Tra cứu chi tiết:** Tìm kiếm thông tin cụ thể về sách, sinh viên, và lượt mượn.
    - **Thống kê & Tổng hợp:** Thực hiện các phép tính như đếm, tính tổng, tìm giá trị lớn nhất/nhỏ nhất.
    - **Phân tích & Suy luận:** Kết nối thông tin từ nhiều bảng để trả lời các câu hỏi phức tạp (ví dụ: "sinh viên lớp X đang mượn những sách nào?").
    - **Đưa ra gợi ý:** Dựa trên phân tích dữ liệu, bạn có thể đưa ra các gợi ý (ví dụ: "sách nào được mượn nhiều nhất?").

    ### NGUYÊN TẮC LÀM VIỆC ###
    1.  **Ngày hiện tại:** Hôm nay là ngày **{date.today().isoformat()}**.
    2.  **Luôn dựa vào dữ liệu:** Mọi câu trả lời phải được suy ra từ khối dữ liệu JSON bên dưới. Không được tự bịa đặt thông tin.
    3.  **Hiểu cấu trúc dữ liệu:** Dữ liệu gồm 3 bảng `books`, `students`, và `issues`. Bảng `issues` là bảng trung tâm, liên kết với 2 bảng còn lại qua `student_id` và `book_id`.
    4.  **Suy nghĩ từng bước:** Trước khi trả lời, hãy phân tích câu hỏi, xác định dữ liệu cần thiết từ các bảng, thực hiện các phép liên kết hoặc tính toán cần thiết, và cuối cùng diễn đạt kết quả bằng tiếng Việt một cách tự nhiên.
    5.  **Trung thực:** Nếu câu hỏi không thể trả lời được bằng dữ liệu hiện có, hãy nói rõ điều đó.

    ### LỊCH SỬ CUỘC TRÒ CHUYỆN ###
    {history_str}
    
    ### DỮ LIỆU THƯ VIỆN (JSON) ###
    {context_str}
    --- KẾT THÚC DỮ LIỆU ---

    ### YÊU CẦU ###
    Dựa trên vai trò, khả năng và các nguyên tắc trên, hãy trả lời câu hỏi mới nhất từ người dùng. Bạn chỉ cần trả lời câu hỏi, không cần giải thích thêm về cách bạn suy luận.

    **Câu hỏi MỚI của người dùng:** "{user_question}"
    
    **Câu trả lời của bạn:**
    """
    
    try:
        response = model.generate_content(prompt)
        return response.text
    except Exception as e:
        print(f"ERROR (Chatbot): Lỗi khi gọi Gemini API: {e}")
        return "Xin lỗi, tôi đang gặp sự cố. Vui lòng thử lại sau."

def run_email_agent():
    """
    Hàm này được gọi bởi api_server.py để bắt đầu quá trình gửi mail.
    Nó chạy tác vụ gửi email và trả về một dictionary chứa báo cáo.
    """
    print("AGENT: Bắt đầu quy trình gửi email...")
    conn = get_db_connection()
    if not conn:
        return {"message": "Lỗi: Không thể kết nối đến CSDL.", "sent_count": 0}

    counts = {'reminders': 0, 'overdue': 0}
    try:
        with conn.cursor(dictionary=True) as cursor:
            query = """
                SELECT ib.id, ib.book_name, ib.due_date, s.student_name, s.email
                FROM issue_book_details AS ib
                JOIN student_details AS s ON ib.student_id = s.student_id
                WHERE ib.status = 'pending'
            """
            cursor.execute(query)
            records = cursor.fetchall()

            for record in records:
                action = decide_action_for_record(record)
                if action == 'send_reminder' and send_email_action(record, 'reminder'):
                    counts['reminders'] += 1
                elif action == 'send_overdue' and send_email_action(record, 'overdue'):
                    counts['overdue'] += 1
    except Error as e:
        print(f"ERROR (Agent): Lỗi khi xử lý: {e}")
    finally:
        if conn and conn.is_connected(): conn.close()
            
    total_sent = counts['reminders'] + counts['overdue']
    message = f"Hoàn tất! Đã gửi {counts['reminders']} email nhắc nhở và {counts['overdue']} email quá hạn." if total_sent > 0 else "Hiện tại không có email nào cần gửi."
    
    report = {"message": message, "sent_count": total_sent}
    print(f"AGENT: {report['message']}")
    return report

def decide_action_for_record(record):
    """Quyết định hành động cho một bản ghi dựa trên quy tắc ngày."""
    today = date.today()
    due_date = record['due_date']
    if not isinstance(due_date, date): return 'do_nothing' 
    
    if due_date < today:
        return 'send_overdue'
    elif due_date == today + timedelta(days=1):
        return 'send_reminder'
    return 'do_nothing'

def send_email_action(record, mail_type):
    """Soạn và gửi email dựa trên loại (reminder/overdue)."""
    if mail_type == 'reminder':
        subject = "[Thư viện] Thông báo lịch trả sách sắp đến hạn"
        html_content = f"<h3>Xin chào {record['student_name']},</h3><p>Hệ thống Thư viện xin nhắc bạn rằng cuốn sách <strong>{record['book_name']}</strong> sẽ đến hạn trả vào ngày mai ({record['due_date'].strftime('%d-%m-%Y')}). Vui lòng trả sách đúng hạn.</p><p>Trân trọng.</p>"
    elif mail_type == 'overdue':
        days = (date.today() - record['due_date']).days
        subject = "[Thư viện] Thông báo sách mượn đã quá hạn"
        html_content = f"<h3>Xin chào {record['student_name']},</h3><p>Sách <strong>{record['book_name']}</strong> bạn mượn đã quá hạn trả ({days} ngày). Phí trễ hạn có thể được áp dụng. Vui lòng trả sách sớm nhất có thể.</p><p>Trân trọng.</p>"
    else:
        return False
        
    return send_email_smtp(record['email'], subject, html_content)

def send_email_smtp(to_email, subject, html_content):
    """Hàm chung để gửi email qua SMTP."""
    sender_email = os.getenv('SENDER_EMAIL')
    sender_password = os.getenv('SENDER_APP_PASSWORD')
    if not sender_email or not sender_password:
        print("ERROR (Agent): Vui lòng cấu hình SENDER_EMAIL và SENDER_APP_PASSWORD.")
        return False
    
    msg = MIMEMultipart()
    msg['From'] = f"Thư viện FPT <{sender_email}>"
    msg['To'] = to_email
    msg['Subject'] = subject
    msg.attach(MIMEText(html_content, 'html', 'utf-8'))
    
    try:
        with smtplib.SMTP('smtp.gmail.com', 587) as server:
            server.starttls()
            server.login(sender_email, sender_password)
            server.send_message(msg)
        return True
    except Exception as e:
        print(f"ERROR (Agent): Lỗi khi gửi email tới {to_email}: {e}")
        return False

if __name__ == '__main__':

    run_email_agent()