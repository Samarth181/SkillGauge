import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { upload } from "../api";
import "./Dashboard.css";

export default function Dashboard() {
  const [file, setFile] = useState(null);
  const [jobDescription, setJobDescription] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  async function submit(e) {
    e.preventDefault();
    setError("");

    if (!file) {
      setError("Please choose your resume as a PDF.");
      return;
    }
    if (!jobDescription.trim()) {
      setError("Please paste the job description.");
      return;
    }

    setLoading(true);
    try {
      const formData = new FormData();
      formData.append("resume", file);
      formData.append("jobDescription", jobDescription);

      const result = await upload("/api/analyses", formData);
      navigate(`/results/${result.id}`);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <>
      <div className="dashboard-head">
        <h1>Analyze your resume</h1>
        <p className="muted">
          Upload your resume, paste a job description, and see how ready you are for the role.
        </p>
      </div>

      <div className="analyze-grid">
        <form className="panel" onSubmit={submit}>
          <div className="field">
            <label htmlFor="resume">Resume (PDF)</label>
            <input
              id="resume"
              type="file"
              accept=".pdf,application/pdf"
              onChange={(e) => setFile(e.target.files[0] || null)}
            />
            <span className="hint">
              {file ? `Selected: ${file.name}` : "PDF only, up to 5 MB."}
            </span>
          </div>

          <div className="field">
            <label htmlFor="jobDescription">Job description</label>
            <textarea
              id="jobDescription"
              value={jobDescription}
              maxLength={10000}
              placeholder="Paste the full job description here, including responsibilities and required skills..."
              onChange={(e) => setJobDescription(e.target.value)}
            />
            <span className="hint">{jobDescription.length} / 10,000 characters</span>
          </div>

          {error && <p className="error">{error}</p>}

          <div className="form-actions">
            <button className="btn btn-primary" disabled={loading}>
              {loading ? "Analyzing with Gemini..." : "Analyze resume"}
            </button>
            {loading && <span className="hint">This can take a few seconds.</span>}
          </div>
        </form>

        <aside className="panel steps">
          <h2>How it works</h2>
          <ol>
            <li><strong>Upload</strong> your resume PDF.</li>
            <li><strong>Paste</strong> the job description.</li>
            <li><strong>Analyze</strong> with Gemini AI.</li>
            <li><strong>Review</strong> your score and next steps.</li>
          </ol>

          <div className="tip">
            Tip: use a text-based PDF. Scanned image resumes cannot be read.
          </div>

          <Link to="/history" className="btn">View analysis history</Link>
        </aside>
      </div>
    </>
  );
}
