from flask import Flask, request, jsonify
from transformers import pipeline

app = Flask(__name__)
summarizer = pipeline("summarization", model="t5-small")

@app.route("/summarize", methods=["POST"])
def summarize():
    data = request.get_json(force=True)
    text = data.get("text", "").strip()

    if not text:
        return jsonify({"summary": "", "error": "No text provided"}), 400

    try:
        summary_text = summarizer(text[:1000], max_length=130, min_length=30, do_sample=False)[0]['summary_text']
        return jsonify({"summary": summary_text})

    except Exception as e:
        return jsonify({"summary": "", "error": str(e)}), 500

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000)
