
import { useEffect, useState } from 'react';
import './App.css';

function App() {
    const [matches, setMatches] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [lastUpdated, setLastUpdated] = useState(null);
    const [refreshing, setRefreshing] = useState(false);

    const fetchMatches = async () => {
        try {
            setRefreshing(true);

            const response = await fetch('/api/cricket/matches');

            if (!response.ok) {
                throw new Error('Unable to fetch live cricket matches');
            }

            const data = await response.json();

            setMatches(Array.isArray(data) ? data : []);
            setError('');
            setLastUpdated(new Date());
        } catch (err) {
            setError(err.message || 'Something went wrong');
        } finally {
            setLoading(false);
            setRefreshing(false);
        }
    };

    useEffect(() => {
        fetchMatches();

        const interval = setInterval(fetchMatches, 60000);

        return () => clearInterval(interval);
    }, []);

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

                    <div className="cricket-icon">🏏</div>
                </section>

                <section className="match-section" id="score">
                    <div className="section-heading">
                        <h2>Live Cricket Matches</h2>

                        <button
                            className="login-btn"
                            onClick={fetchMatches}
                            disabled={refreshing}
                        >
                            {refreshing ? 'Refreshing...' : 'Refresh'}
                        </button>
                    </div>

                    {lastUpdated && (
                        <p className="welcome-text">
                            Last updated: {lastUpdated.toLocaleTimeString()}
                        </p>
                    )}

                    {loading && <p>Loading live matches...</p>}

                    {error && <p>{error}</p>}

                    {!loading && !error && matches.length === 0 && (
                        <div className="match-card">
                            <h3>No live matches currently</h3>
                            <p>Please check again later.</p>
                        </div>
                    )}

                    <div className="matches-grid">
                        {matches.map((match) => (
                            <div className="match-card" key={match.id}>
                                <div className="match-info">
                                    <span>
                                        {match.matchType || 'CRICKET'} • {match.name}
                                    </span>
                                    <span>{match.venue || 'Venue not available'}</span>
                                </div>

                                <div className="section-heading">
                                    <span
                                        className={`match-status ${match.matchEnded
                                            ? 'completed'
                                            : match.matchStarted
                                                ? 'live'
                                                : 'upcoming'
                                            }`}
                                    >
                                        {match.matchEnded
                                            ? '● COMPLETED'
                                            : match.matchStarted
                                                ? '● LIVE'
                                                : '● UPCOMING'}
                                    </span>
                                </div>

                                <div className="teams">
                                    {match.teams?.map((team, index) => (
                                        <div className="team" key={`${match.id}-${team}`}>
                                            <div className="team-flag">
                                                {index === 0 ? '🏏' : '🏆'}
                                            </div>
                                            <h2>{team}</h2>
                                        </div>
                                    ))}
                                </div>

                                <div className="innings-scores">
                                    {match.scores?.length > 0 ? (
                                        match.scores.map((score, index) => (
                                            <p key={`${match.id}-score-${index}`}>
                                                <strong>{score.inning}</strong>
                                                {' — '}
                                                {score.runs}/{score.wickets}
                                                {' ('}{score.overs} overs{')'}
                                            </p>
                                        ))
                                    ) : (
                                        <p>Score not available yet.</p>
                                    )}
                                </div>

                                <div className="match-footer">
                                    <span>{match.status || 'Match in progress'}</span>
                                    <span>
                                        {match.matchEnded
                                            ? 'Completed'
                                            : match.matchStarted
                                                ? 'In Progress'
                                                : 'Not Started'}
                                    </span>
                                </div>
                            </div>
                        ))}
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
