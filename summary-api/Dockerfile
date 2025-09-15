FROM python:3.10-slim

WORKDIR /app
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY summarize.py .

EXPOSE 5000
CMD ["python", "summarize.py"]