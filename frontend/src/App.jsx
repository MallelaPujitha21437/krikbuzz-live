
import './App.css';

const matches = [
  {
    team1: 'IND',
    team2: 'AUS',
    score1: '186/4',
    score2: '142/3',
    overs: '15.2',
    status: 'LIVE',
    venue: 'Narendra Modi Stadium',
  },
];

function App() {
  const match = matches[0];

  return (
    <div className="app">
      <header className="navbar">
        <div className="logo">
          <span className="logo-icon">🏏</span>
          Krikbuzz <span>Live</span>
        </div>

        <nav>
          <a href="#score">Live Score</a>
          <a href="#predictions">Predictions</a>
          <a href="#leaderboard">Leaderboard</a>
          <a href="#chat">Fan Chat</a>
        </nav>

        <button className="login-btn">Login</button>
      </header>

      <main className="container">
        <section className="welcome">
          <div>
            <p className="eyebrow">YOUR REAL-TIME CRICKET CENTRE</p>
            <h1>Every ball. Every moment.</h1>
            <p className="welcome-text">
              Follow live cricket, predict match outcomes and enjoy
              the game with fans.
            </p>
          </div>
          <div className="cricket-icon">🏆</div>
        </section>

        <section className="match-section" id="score">
          <div className="section-heading">
            <h2>Live Match</h2>
            <span className="live-label">● LIVE</span>
          </div>

          <div className="match-card">
            <div className="match-info">
              <span>INTERNATIONAL CRICKET</span>
              <span>{match.venue}</span>
            </div>

            <div className="teams">
              <div className="team">
                <div className="team-flag">🇮🇳</div>
                <h2>{match.team1}</h2>
                <p>{match.score1}</p>
              </div>

              <div className="versus">VS</div>

              <div className="team">
                <div className="team-flag">🇦🇺</div>
                <h2>{match.team2}</h2>
                <p>{match.score2}</p>
              </div>
            </div>

            <div className="match-footer">
              <span>Current Over: {match.overs}</span>
              <span>{match.status}</span>
            </div>
          </div>
        </section>

        <section className="features">
          <h2>Explore Krikbuzz</h2>

          <div className="feature-grid">
            <div className="feature-card" id="predictions">
              <span>🎯</span>
              <h3>Match Predictions</h3>
              <p>Predict runs and compete with other fans.</p>
            </div>

            <div className="feature-card" id="leaderboard">
              <span>🏆</span>
              <h3>Leaderboard</h3>
              <p>Check your ranking and track your points.</p>
            </div>

            <div className="feature-card" id="chat">
              <span>💬</span>
              <h3>Fan Chat</h3>
              <p>Share your thoughts with cricket fans.</p>
            </div>

            <div className="feature-card">
              <span>🤖</span>
              <h3>Ask the Match AI</h3>
              <p>Ask questions and get AI-powered answers.</p>
            </div>
          </div>
        </section>

        <footer>
          <p>🏏 Krikbuzz Live — Feel every moment of cricket.</p>
        </footer>
      </main>
    </div>
  );
}

export default App;
