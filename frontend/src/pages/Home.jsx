import React, { useEffect, useState, useCallback } from 'react'
import Navbar from '../components/Navbar'
import Hero from '../components/Hero'
import MovieRow from '../components/MovieRow'
import AiConcierge from '../components/AiConcierge'
import MovieModal from '../components/MovieModal'
import api from '../api/axios'
import { useAuth } from '../context/AuthContext'
import { useNavigate } from 'react-router-dom'

export default function Home() {
  const [categories, setCategories] = useState({})
  const [featured, setFeatured] = useState(null)
  const [selected, setSelected] = useState(null)
  const [searchResults, setSearchResults] = useState(null)
  const [loading, setLoading] = useState(true)
  const { user } = useAuth()
  const navigate = useNavigate()

  const loadData = useCallback(async () => {
    setLoading(true)
    try {
      const [moviesRes, featuredRes] = await Promise.all([
        api.get('/api/movies'),
        api.get('/api/movies/featured'),
      ])
      setCategories(moviesRes.data)
      setFeatured(featuredRes.data[0] || null)
    } catch (err) {
      console.error('Failed to load movies', err)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadData()
  }, [loadData, user])

  const handleSearch = async (query) => {
    if (!query) {
      setSearchResults(null)
      return
    }
    const { data } = await api.get('/api/movies/search', { params: { q: query } })
    setSearchResults(data)
  }

  const toggleWatchlist = async (movie) => {
    if (!user) {
      navigate('/login')
      return
    }
    if (movie.inWatchlist) {
      await api.delete(`/api/watchlist/${movie.id}`)
    } else {
      await api.post(`/api/watchlist/${movie.id}`)
    }
    setSelected((prev) => (prev ? { ...prev, inWatchlist: !prev.inWatchlist } : prev))
    loadData()
  }

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-netflix-black">
        <div className="text-netflix-red font-black text-3xl animate-pulse">STREAMLIX</div>
      </div>
    )
  }

  return (
    <div className="min-h-screen bg-netflix-black pb-16">
      <Navbar onSearch={handleSearch} />

      {searchResults ? (
        <div className="pt-28 px-4 md:px-12">
          <h2 className="text-xl font-semibold mb-4">Search results ({searchResults.length})</h2>
          <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-5 gap-4">
            {searchResults.map((movie) => (
              <button key={movie.id} onClick={() => setSelected(movie)} className="text-left">
                <img src={movie.posterUrl} alt={movie.title} className="w-full h-64 object-cover rounded-md mb-2" />
                <p className="text-sm truncate">{movie.title}</p>
              </button>
            ))}
            {searchResults.length === 0 && (
              <p className="text-gray-400 col-span-full">No titles matched your search.</p>
            )}
          </div>
        </div>
      ) : (
        <>
          <Hero movie={featured} onPlay={setSelected} onMoreInfo={setSelected} />
          <div className="-mt-16 md:-mt-24 relative z-10">
            <div className="pt-8 md:pt-12">
              <AiConcierge onSelectMovie={setSelected} />
            </div>
            {Object.entries(categories).map(([category, movies]) => (
              <MovieRow key={category} title={category} movies={movies} onSelect={setSelected} />
            ))}
          </div>
        </>
      )}

      <MovieModal movie={selected} onClose={() => setSelected(null)} onToggleWatchlist={toggleWatchlist} />
    </div>
  )
}
