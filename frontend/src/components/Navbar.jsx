import React, { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function Navbar({ onSearch }) {
  const [scrolled, setScrolled] = useState(false)
  const [searchOpen, setSearchOpen] = useState(false)
  const [query, setQuery] = useState('')
  const [menuOpen, setMenuOpen] = useState(false)
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 40)
    window.addEventListener('scroll', onScroll)
    return () => window.removeEventListener('scroll', onScroll)
  }, [])

  const submitSearch = (e) => {
    e.preventDefault()
    onSearch?.(query)
  }

  return (
    <nav
      className={`fixed top-0 left-0 right-0 z-40 flex items-center justify-between px-4 md:px-12 py-4 transition-colors duration-300 ${
        scrolled ? 'bg-netflix-black' : 'bg-gradient-to-b from-black/80 to-transparent'
      }`}
    >
      <div className="flex items-center gap-8">
        <Link to="/" className="text-netflix-red font-black text-2xl md:text-3xl tracking-tight">
          STREAMLIX
        </Link>
        <div className="hidden md:flex gap-5 text-sm text-gray-200">
          <Link to="/" className="hover:text-gray-400 transition-colors">Home</Link>
          <Link to="/watchlist" className="hover:text-gray-400 transition-colors">My List</Link>
        </div>
      </div>

      <div className="flex items-center gap-4">
        <form onSubmit={submitSearch} className="flex items-center">
          {searchOpen && (
            <input
              autoFocus
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              onBlur={() => !query && setSearchOpen(false)}
              placeholder="Titles, genres..."
              className="bg-black/70 border border-gray-500 text-sm px-3 py-1.5 mr-2 rounded-sm outline-none focus:border-white w-40 md:w-64 transition-all"
            />
          )}
          <button
            type="button"
            onClick={() => setSearchOpen((v) => !v)}
            className="text-white hover:text-gray-300"
            aria-label="Search"
          >
            🔍
          </button>
        </form>

        {user ? (
          <div className="relative">
            <button
              onClick={() => setMenuOpen((v) => !v)}
              className="w-8 h-8 rounded bg-netflix-red flex items-center justify-center font-bold text-sm"
            >
              {user.username.slice(0, 1).toUpperCase()}
            </button>
            {menuOpen && (
              <div className="absolute right-0 mt-2 w-40 bg-black/95 border border-gray-700 rounded-sm py-2 text-sm animate-fade-in">
                <div className="px-3 py-1.5 text-gray-400 truncate">{user.username}</div>
                <button
                  onClick={() => { logout(); navigate('/login') }}
                  className="w-full text-left px-3 py-1.5 hover:bg-white/10"
                >
                  Sign out
                </button>
              </div>
            )}
          </div>
        ) : (
          <Link to="/login" className="bg-netflix-red text-sm px-4 py-1.5 rounded font-semibold hover:bg-netflix-redDark transition-colors">
            Sign In
          </Link>
        )}
      </div>
    </nav>
  )
}
