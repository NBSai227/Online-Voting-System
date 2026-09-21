"""
VoteSecure - Face Recognition Service (Python)
Run: python app.py
Port: 5001
"""
from flask import Flask, request, jsonify
from flask_cors import CORS
import face_recognition
import numpy as np
import tempfile, os, base64

app = Flask(__name__)
CORS(app)


def save_temp(file_storage):
    tmp = tempfile.NamedTemporaryFile(delete=False, suffix='.jpg')
    file_storage.save(tmp.name)
    return tmp.name


def get_encoding(path):
    img = face_recognition.load_image_file(path)
    encs = face_recognition.face_encodings(img)
    return encs[0] if encs else None


@app.route('/health', methods=['GET'])
def health():
    return jsonify({"status": "ok", "service": "face-recognition"})


@app.route('/verify', methods=['POST'])
def verify():
    stored_path = live_path = None
    try:
        # Accept multipart files
        if 'stored_image' in request.files and 'live_image' in request.files:
            stored_path = save_temp(request.files['stored_image'])
            live_path   = save_temp(request.files['live_image'])
        else:
            return jsonify({"match": False, "message": "Send stored_image and live_image as files."}), 400

        stored_enc = get_encoding(stored_path)
        live_enc   = get_encoding(live_path)

        if stored_enc is None:
            return jsonify({"match": False, "message": "No face found in stored registration photo."}), 422
        if live_enc is None:
            return jsonify({"match": False, "message": "No face detected. Look directly at the camera."}), 422

        results  = face_recognition.compare_faces([stored_enc], live_enc, tolerance=0.5)
        distance = face_recognition.face_distance([stored_enc], live_enc)[0]
        match      = bool(results[0])
        confidence = round((1 - float(distance)) * 100, 2)

        return jsonify({
            "match":      match,
            "confidence": confidence,
            "message":    "Face matched!" if match else "Face did not match. Please try again."
        })

    except Exception as e:
        return jsonify({"match": False, "message": f"Error: {str(e)}"}), 500
    finally:
        for p in [stored_path, live_path]:
            if p and os.path.exists(p):
                try: os.unlink(p)
                except: pass


if __name__ == '__main__':
    print("🔍 Face Recognition Service → http://localhost:5001")
    app.run(host='0.0.0.0', port=5001, debug=True)
