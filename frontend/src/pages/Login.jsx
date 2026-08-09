import React, { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function Login() {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const { login, error, loading } = useAuth()
  const navigate = useNavigate()

  const submit = async (e) => {
    e.preventDefault()
    const ok = await login(username, password)
    if (ok) navigate('/')
  }

  return (
    <div className="min-h-screen relative flex items-center justify-center px-4">
      <div className="absolute inset-0">
        <img
          src="https://picsum.photos/seed/loginbg/1920/1080"
          alt=""
          className="w-full h-full object-cover"
        />
        <div className="absolute inset-0 bg-black/70" />
      </div>

      <Link to="/" className="absolute top-6 left-6 md:left-12 text-netflix-red font-black text-3xl z-10">
        STREAMLIX
      </Link>

      <form onSubmit={submit} className="relative z-10 bg-black/75 p-8 md:p-14 rounded-md w-full max-w-md">
        <h1 className="text-3xl font-bold mb-6">Sign In</h1>

        {error && (
          <div className="bg-orange-900/40 border border-orange-600 text-orange-200 text-sm px-3 py-2 rounded mb-4">
            {error}
          </div>
        )}

        <input
          value={username}
          onChange={(e) => setUsername(e.target.value)}
          placeholder="Username"
          required
          className="w-full bg-neutral-800 border border-neutral-700 rounded px-4 py-3 mb-3 outline-none focus:border-white"
        />
        <input
          type="password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          placeholder="Password"
          required
          className="w-full bg-neutral-800 border border-neutral-700 rounded px-4 py-3 mb-5 outline-none focus:border-white"
        />

        <button
          type="submit"
          disabled={loading}
          className="w-full bg-netflix-red hover:bg-netflix-redDark transition-colors rounded py-3 font-bold disabled:opacity-60"
        >
          {loading ? 'Signing in…' : 'Sign In'}
        </button>

        <p className="text-gray-400 text-sm mt-6">
          New to Streamlix?{' '}
          <Link to="/signup" className="text-white hover:underline">
            Sign up now.
          </Link>
        </p>
      </form>
    </div>
  )
}
