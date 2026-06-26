FROM python:3.12-slim

WORKDIR /app

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY watcher.py .

# Run as root so /state volume is writable (offsets.json).
CMD ["python", "-u", "watcher.py"]
