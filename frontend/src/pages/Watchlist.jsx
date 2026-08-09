import React, { useEffect, useState, useCallback } from 'react'
import Navbar from '../components/Navbar'
import MovieCard from '../components/MovieCard'
import MovieModal from '../components/MovieModal'
import api from '../api/axios'

export default function Watchlist() {
  const [movies, setMovies] = useState([])
  const [selected, setSelected] = useState(null)
  const [loading, setLoading] = useState(true)

  const load = useCallback(async () => {
    setLoading(true)
    try {
      const { data } = await api.get('/api/watchlist')
      setMovies(data)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    load()
  }, [load])

  const toggleWatchlist = async (movie) => {
    await api.delete(`/api/watchlist/${movie.id}`)
    setSelected(null)
    load()
  }

  return (
    <div className="min-h-screen bg-netflix-black pb-16">
      <Navbar />
      <div className="pt-28 px-4 md:px-12">
        <h1 className="text-2xl md:text-3xl font-bold mb-6">My List</h1>

        {loading ? (
          <p className="text-gray-400">Loading…</p>
        ) : movies.length === 0 ? (
          <p className="text-gray-400">
            Your list is empty. Browse the catalog and tap the + icon on any title to add it here.
          </p>
        ) : (
          <div className="flex flex-wrap gap-3">
            {movies.map((movie) => (
              <MovieCard key={movie.id} movie={movie} onClick={setSelected} />
            ))}
          </div>
        )}
      </div>

      <MovieModal movie={selected} onClose={() => setSelected(null)} onToggleWatchlist={toggleWatchlist} />
    </div>
  )
}
