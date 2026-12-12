import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../api";
import "./History.css";

function scoreClass(score) {
  if (score >= 75) return "high";
  if (score >= 50) return "mid";
  return "low";
}

export default function History() {
  const [analyses, setAnalyses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function load() {
      try {
        setAnalyses(await api("/api/analyses"));
      } catch (err) {
        setError(err.message);
      } finally {
        setLoading(false);
      }
    }
    load();
  }, []);

  return (
    <>
      <div className="page-head">
        <div>
          <h1>Analysis history</h1>
          <p>Every resume analysis you have run.</p>
        </div>
        <Link className="btn btn-primary" to="/">New analysis</Link>
      </div>

      {error && <p className="error">{error}</p>}

      {loading ? (
        <p className="muted">Loading...</p>
      ) : analyses.length === 0 ? (
        <section className="panel empty">
          <h2>No analyses yet</h2>
          <p>Upload your first resume to see your job readiness.</p>
          <Link className="btn btn-primary" to="/">Analyze my resume</Link>
        </section>
      ) : (
        <div className="history-list">
          {analyses.map((analysis) => (
            <Link key={analysis.id} to={`/results/${analysis.id}`} className="history-item">
              <span className={"score-pill " + scoreClass(analysis.readinessScore)}>
                {analysis.readinessScore}
              </span>
              <div className="history-text">
                <strong>{analysis.jobPreview || "Job analysis"}</strong>
                <span>{new Date(analysis.createdAt).toLocaleString()}</span>
              </div>
              <span className="history-arrow">→</span>
            </Link>
          ))}
        </div>
      )}
    </>
  );
}
