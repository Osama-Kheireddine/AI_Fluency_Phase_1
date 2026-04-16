import { useEffect, useState } from 'react'
import ReactMarkdown from 'react-markdown'

function getBestOdds(bookmakers) {
    const best = {}
    bookmakers.forEach(bookmaker => {
        bookmaker.markets[0]?.outcomes.forEach(outcome => {
            if (!best[outcome.name] || outcome.price > best[outcome.name].price) {
                best[outcome.name] = {
                    price: outcome.price,
                    bookmaker: bookmaker.title
                }
            }
        })
    })
    return best
}

function App() {
    const [sports, setSports] = useState([])
    const [selectedSport, setSelectedSport] = useState('soccer_epl')
    const [odds, setOdds] = useState([])
    const [loading, setLoading] = useState(false)
    const [analysis, setAnalysis] = useState(null)
    const [analysing, setAnalysing] = useState(false)

    useEffect(() => {
        fetch('/api/sports')
            .then(res => res.json())
            .then(data => setSports(data))
    }, [])

    useEffect(() => {
        if (!selectedSport) return
        setLoading(true)
        setAnalysis(null)
        fetch(`/api/odds/${selectedSport}`)
            .then(res => res.json())
            .then(data => {
                setOdds(data)
                setLoading(false)
            })
    }, [selectedSport])

    const analyseAll = () => {
        setAnalysing(true)
        setAnalysis(null)
        fetch(`/api/analyse/${selectedSport}`)
            .then(res => {
                console.log('Status:', res.status)
                console.log('Ok:', res.ok)
                return res.json()
            })
            .then(data => {
                setAnalysis(data.analysis)
                setAnalysing(false)
            })
            .catch(err => {
                console.error('Error:', err)
                setAnalysing(false)
            })
    }

    return (
        <div style={{ padding: '2rem', fontFamily: 'sans-serif', maxWidth: '900px', margin: '0 auto' }}>
            <h1>Odds Dashboard</h1>

            <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', marginBottom: '1.5rem' }}>
                <select
                    value={selectedSport}
                    onChange={e => setSelectedSport(e.target.value)}
                    style={{
                        background: '#1a1a1a',
                        color: 'white',
                        border: '1px solid #444',
                        borderRadius: '6px',
                        padding: '0.5rem 1rem',
                        fontSize: '0.95rem',
                        cursor: 'pointer'
                    }}
                >
                    {sports.map(sport => (
                        <option key={sport.key} value={sport.key}>{sport.title}</option>
                    ))}
                </select>

                <p style={{ color: '#888', margin: 0 }}>{odds.length} matches</p>

                <button
                    onClick={analyseAll}
                    disabled={analysing || loading}
                    style={{
                        background: '#6366f1',
                        color: 'white',
                        border: 'none',
                        borderRadius: '6px',
                        padding: '0.5rem 1.25rem',
                        cursor: analysing ? 'not-allowed' : 'pointer',
                        opacity: analysing ? 0.6 : 1
                    }}
                >
                    {analysing ? 'Analysing...' : 'Analyse with AI'}
                </button>
            </div>

            {analysis && (
                <div style={{
                    background: '#1a1a2e',
                    border: '1px solid #6366f1',
                    borderRadius: '8px',
                    padding: '1.25rem',
                    marginBottom: '2rem',
                    lineHeight: '1.6'
                }}>
                    <strong style={{ color: '#6366f1' }}>AI Analysis</strong>
                    <ReactMarkdown>{analysis}</ReactMarkdown>
                </div>
            )}

            {loading && <p style={{ color: '#888' }}>Loading odds...</p>}

            {!loading && odds.map(match => {
                const best = getBestOdds(match.bookmakers)
                return (
                    <div key={match.id} style={{
                        border: '1px solid #333',
                        borderRadius: '8px',
                        padding: '1rem',
                        marginBottom: '1rem'
                    }}>
                        <h2 style={{ margin: '0 0 0.25rem' }}>
                            {match.home_team} vs {match.away_team}
                        </h2>
                        <p style={{ color: '#888', margin: '0 0 1rem', fontSize: '0.9rem' }}>
                            {new Date(match.commence_time).toLocaleString()}
                        </p>
                        <div style={{ display: 'flex', gap: '1rem' }}>
                            {Object.entries(best).map(([outcome, { price, bookmaker }]) => (
                                <div key={outcome} style={{
                                    flex: 1,
                                    background: '#1a1a1a',
                                    border: '1px solid #444',
                                    borderRadius: '8px',
                                    padding: '0.75rem 1rem'
                                }}>
                                    <div style={{ color: '#aaa', fontSize: '0.85rem' }}>{outcome}</div>
                                    <div style={{ fontWeight: 'bold', fontSize: '1.4rem', margin: '0.25rem 0' }}>{price}</div>
                                    <div style={{ color: '#666', fontSize: '0.8rem' }}>{bookmaker}</div>
                                </div>
                            ))}
                        </div>
                    </div>
                )
            })}
        </div>
    )
}

export default App