import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { api } from "../api";
import "./Results.css";

function scoreTitle(score) {
  if (score >= 80) return "Strong match";
  if (score >= 60) return "Good match";
  if (score >= 40) return "Getting there";
  return "Needs focused study";
}

function scoreText(score) {
  if (score >= 80) {
    return "Your resume already covers most of what this role asks for. Polish the missing areas and apply with confidence.";
  }
  if (score >= 60) {
    return "You cover the core of this role. Closing a few skill gaps will make your application much stronger.";
  }
  if (score >= 40) {
    return "You have a useful starting point. Focus on the missing skills below before applying.";
  }
  return "There is a significant gap between this resume and the job. Use the learning plan below to build the basics first.";
}

export default function Results() {
  const { id } = useParams();
  const [analysis, setAnalysis] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function load() {
      try {
        setAnalysis(await api(`/api/analyses/${id}`));
      } catch (err) {
        setError(err.message);
      } finally {
        setLoading(false);
      }
    }
    load();
  }, [id]);

  if (loading) return <p className="muted">Loading your results...</p>;

  if (error) {
    return (
      <section className="panel">
        <h1>Results not available</h1>
        <p className="error">{error}</p>
        <Link className="btn" to="/">Back to dashboard</Link>
      </section>
    );
  }

  return (
    <>
      <div className="results-top">
        <div>
          <h1>Your readiness report</h1>
          <p className="muted">
            Analyzed on {new Date(analysis.createdAt).toLocaleString()}
          </p>
        </div>
        <div className="results-actions">
          <Link className="btn" to="/history">Analysis history</Link>
          <Link className="btn btn-primary" to="/">Analyze another</Link>
        </div>
      </div>

      <section className="panel">
        <div className="score-card">
          <div className="score-ring" style={{ "--score": analysis.readinessScore }}>
            <div className="score-inner">
              <strong>{analysis.readinessScore}</strong>
              <span>out of 100</span>
            </div>
          </div>
          <div className="score-copy">
            <span className="badge">Readiness score</span>
            <h2>{scoreTitle(analysis.readinessScore)}</h2>
            <p>{scoreText(analysis.readinessScore)}</p>
          </div>
        </div>
      </section>

      <div className="results-grid">
        <section className="panel">
          <div className="panel-header">
            <div>
              <h2>Matched skills</h2>
              <p>Found in both your resume and the job description.</p>
            </div>
          </div>
          {analysis.matchedSkills.length > 0 ? (
            <ul className="chips">
              {analysis.matchedSkills.map((skill, index) => (
                <li className="chip chip-good" key={`${skill}-${index}`}>{skill}</li>
              ))}
            </ul>
          ) : (
            <p className="muted">No matched skills found.</p>
          )}
        </section>

        <section className="panel">
          <div className="panel-header">
            <div>
              <h2>Missing skills</h2>
              <p>Asked for in the job but not found in your resume.</p>
            </div>
          </div>
          {analysis.missingSkills.length > 0 ? (
            <ul className="chips">
              {analysis.missingSkills.map((skill, index) => (
                <li className="chip chip-missing" key={`${skill}-${index}`}>{skill}</li>
              ))}
            </ul>
          ) : (
            <p className="muted">No missing skills found. Nice work!</p>
          )}
        </section>

        <section className="panel">
          <div className="panel-header">
            <div>
              <h2>Skills to learn</h2>
              <p>A practical learning order for this role.</p>
            </div>
          </div>
          {analysis.skillsToLearn.length > 0 ? (
            <ol className="learn-list">
              {analysis.skillsToLearn.map((skill, index) => (
                <li key={`${skill}-${index}`}>{skill}</li>
              ))}
            </ol>
          ) : (
            <p className="muted">No learning suggestions returned.</p>
          )}
        </section>

        <section className="panel">
          <div className="panel-header">
            <div>
              <h2>AI recommendations</h2>
              <p>Next steps suggested by Gemini.</p>
            </div>
          </div>
          {analysis.recommendations.length > 0 ? (
            <ol className="rec-list">
              {analysis.recommendations.map((tip, index) => (
                <li key={`${tip}-${index}`}>{tip}</li>
              ))}
            </ol>
          ) : (
            <p className="muted">No recommendations returned.</p>
          )}
        </section>
      </div>

      <details className="panel job-details">
        <summary>Job description used for this analysis</summary>
        <p>{analysis.jobDescription}</p>
      </details>
    </>
  );
}
