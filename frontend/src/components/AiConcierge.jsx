import React, { useState } from 'react'
import api from '../api/axios'
import MovieCard from './MovieCard'

const EXAMPLE_PROMPTS = [
  'Something like Inception but under two hours',
  'A cozy comedy for a rainy night',
  'Scary but not too gory',
  'An emotional drama that will make me cry',
]

export default function AiConcierge({ onSelectMovie }) {
  const [query, setQuery] = useState('')
  const [loading, setLoading] = useState(false)
  const [result, setResult] = useState(null)
  const [error, setError] = useState('')

  const ask = async (q) => {
    const text = (q ?? query).trim()
    if (!text) return
    setLoading(true)
    setError('')
    setResult(null)
    try {
      const { data } = await api.post('/api/ai/recommend', { query: text })
      setResult(data)
    } catch (err) {
      setError(
        err.response?.data?.message ||
          'The AI concierge is unavailable right now. Make sure ANTHROPIC_API_KEY is set on the backend.'
      )
    } finally {
      setLoading(false)
    }
  }

  const submit = (e) => {
    e.preventDefault()
    ask()
  }

  return (
    <div className="px-4 md:px-12 mb-10 md:mb-12">
      <div className="bg-gradient-to-r from-neutral-900 to-neutral-800/60 border border-neutral-700 rounded-lg p-5 md:p-6">
        <div className="flex items-center gap-2 mb-1">
          <span className="text-lg">✨</span>
          <h2 className="text-lg md:text-xl font-semibold">Ask the AI Concierge</h2>
        </div>
        <p className="text-sm text-gray-400 mb-4">
          Describe what you're in the mood for, in plain English — powered by Claude.
        </p>

        <form onSubmit={submit} className="flex flex-col sm:flex-row gap-2 mb-3">
          <input
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="e.g. something like Inception but under two hours…"
            className="flex-1 bg-black/60 border border-neutral-600 rounded px-4 py-2.5 text-sm outline-none focus:border-white"
          />
          <button
            type="submit"
            disabled={loading}
            className="bg-netflix-red hover:bg-netflix-redDark transition-colors rounded px-6 py-2.5 text-sm font-bold disabled:opacity-60 whitespace-nowrap"
          >
            {loading ? 'Thinking…' : 'Ask Claude'}
          </button>
        </form>

        {!result && !error && (
          <div className="flex flex-wrap gap-2">
            {EXAMPLE_PROMPTS.map((p) => (
              <button
                key={p}
                onClick={() => {
                  setQuery(p)
                  ask(p)
                }}
                className="text-xs text-gray-300 bg-white/5 hover:bg-white/10 border border-neutral-700 rounded-full px-3 py-1.5 transition-colors"
              >
                {p}
              </button>
            ))}
          </div>
        )}

        {error && (
          <div className="bg-orange-900/30 border border-orange-700/50 text-orange-200 text-sm px-3 py-2 rounded mt-2">
            {error}
          </div>
        )}

        {result && (
          <div className="mt-4 animate-fade-in">
            <p className="text-sm text-gray-200 mb-4">{result.message}</p>
            {result.recommendations?.length > 0 ? (
              <div className="flex gap-3 overflow-x-auto pb-1 [&::-webkit-scrollbar]:hidden" style={{ scrollbarWidth: 'none' }}>
                {result.recommendations.map((movie) => (
                  <MovieCard key={movie.id} movie={movie} onClick={onSelectMovie} />
                ))}
              </div>
            ) : (
              <p className="text-sm text-gray-500">No close matches in the catalog for that one — try another mood.</p>
            )}
          </div>
        )}
      </div>
    </div>
  )
}
