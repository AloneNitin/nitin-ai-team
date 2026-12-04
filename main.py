import requests, os

KEY = os.environ.get('OPENROUTER_KEY', '')
TOKEN = os.environ.get('TELEGRAM_TOKEN', '')
CHAT_ID = os.environ.get('TELEGRAM_CHAT_ID', '')

def send_telegram(text):
    url = f"https://api.telegram.org/bot{TOKEN}/sendMessage"
    requests.post(url, json={'chat_id': CHAT_ID, 'text': text}, timeout=20)
    print("Telegram SENT")

def ask_ai(prompt):
    try:
        r = requests.post(
            'https://openrouter.ai/api/v1/chat/completions',
            headers={'Authorization': 'Bearer ' + KEY, 'Content-Type': 'application/json'},
            json={'model': 'openai/gpt-4o-mini', 'messages': [{'role': 'user', 'content': prompt}]},
            timeout=60
        )
        print("Status:", r.status_code)
        data = r.json()
        if 'choices' in data:
            return data['choices'][0]['message']['content']
        else:
            return "OpenRouter Error: " + str(data.get('error', {}).get('message', 'Key kharab ya Credit khatam'))
    except Exception as e:
        return "Error: " + str(e)

idea = ask_ai("Give 1 powerful business idea for Punjab youth in Punjabi Roman, short and practical.")
plan = ask_ai("Is idea layi 3 step plan de Punjabi Roman ch: " + idea)
moto = ask_ai("Give 1 line powerful motivation in Punjabi Roman for Nitin.")

msg = "NITIN AI TEAM - FULL REPORT\n\nIDEA:\n" + idea + "\n\nPLAN:\n" + plan + "\n\nMOTIVATION:\n" + moto + "\n\nTeam LIVE hai veer!"
print(msg)
send_telegram(msg)
