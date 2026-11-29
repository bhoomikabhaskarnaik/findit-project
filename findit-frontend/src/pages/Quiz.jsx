import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import { api } from "../api.js";

export default function Quiz() {
  const { lostId, foundId } = useParams();
  const [state, setState] = useState(null);
  const [choice, setChoice] = useState("");
  const [location, setLocation] = useState(null);
  const [returned, setReturned] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    api.post("/api/verify/start", { lostReportId: Number(lostId), foundItemId: Number(foundId) })
      .then(setState).catch((e) => setError(e.message));
  }, [lostId, foundId]);

  // when verified, reveal the location
  useEffect(() => {
    if (state?.status === "VERIFIED" && !location)
      api.get(`/api/found/${foundId}/location`).then(setLocation).catch((e) => setError(e.message));
  }, [state]);

  const submit = async () => {
    setError("");
    try {
      const next = await api.post(`/api/verify/${state.sessionId}/answer`, { answer: choice });
      setChoice("");
      setState(next);
    } catch (e) {
      setError(e.message);
    }
  };

  const received = async () => {
    try {
      await api.post(`/api/found/${foundId}/received`);
      setReturned(true);
    } catch (e) {
      setError(e.message);
    }
  };

  if (error && !state) return <p className="error">{error}</p>;
  if (!state) return <p>Loading...</p>;

  if (returned) return <div className="card narrow"><h2>🎉 Item returned</h2><p>Glad you got it back. The finder has been notified.</p></div>;

  if (state.status === "VERIFIED")
    return (
      <div className="card narrow">
        <h2>✅ Verification successful</h2>
        {location ? (
          <>
            <p>Collect your item at: <b>{location.locationLabel}</b></p>
            {location.mapLink && <a className="btn" href={location.mapLink} target="_blank" rel="noreferrer">Open map</a>}
            <button className="success" onClick={received}>I Received My Item</button>
          </>
        ) : <p>Loading location...</p>}
        {error && <p className="error">{error}</p>}
      </div>
    );

  if (state.status === "LOCKED")
    return <div className="card narrow"><h2>🔒 Locked</h2><p>{state.message || "No attempts left."}</p></div>;

  return (
    <div className="card narrow">
      <h2>Ownership quiz</h2>
      <p className="hint">
        Attempt {state.attemptsUsed + 1} of {state.totalAttempts} • Question {state.questionNumber} of {state.totalQuestions}
      </p>
      {state.message && <p className={state.message.startsWith("Wrong") ? "error" : "ok"}>{state.message}</p>}
      <h4>{state.question.text}</h4>
      {state.question.options.map((o, i) => (
        <label className="option" key={o}>
          <input type="radio" name="opt" checked={choice === o} onChange={() => setChoice(o)} />
          {String.fromCharCode(65 + i)}. {o}
        </label>
      ))}
      {error && <p className="error">{error}</p>}
      <button disabled={!choice} onClick={submit}>Submit answer</button>
      <p className="hint">A wrong answer ends the current attempt and restarts from question 1.</p>
    </div>
  );
}
