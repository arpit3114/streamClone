import React, { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function Signup() {
  const [username, setUsername] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const { register, error, loading } = useAuth()
  const navigate = useNavigate()

  const submit = async (e) => {
    e.preventDefault()
    const ok = await register(username, email, password)
    if (ok) navigate('/')
  }

  return (
    <div className="min-h-screen relative flex items-center justify-center px-4">
      <div className="absolute inset-0">
        <img
          src="https://picsum.photos/seed/signupbg/1920/1080"
          alt=""
          className="w-full h-full object-cover"
        />
        <div className="absolute inset-0 bg-black/70" />
      </div>

      <Link to="/" className="absolute top-6 left-6 md:left-12 text-netflix-red font-black text-3xl z-10">
        STREAMLIX
      </Link>

      <form onSubmit={submit} className="relative z-10 bg-black/75 p-8 md:p-14 rounded-md w-full max-w-md">
        <h1 className="text-3xl font-bold mb-6">Create Account</h1>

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
          minLength={3}
          className="w-full bg-neutral-800 border border-neutral-700 rounded px-4 py-3 mb-3 outline-none focus:border-white"
        />
        <input
          type="email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          placeholder="Email"
          required
          className="w-full bg-neutral-800 border border-neutral-700 rounded px-4 py-3 mb-3 outline-none focus:border-white"
        />
        <input
          type="password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          placeholder="Password (min. 6 characters)"
          required
          minLength={6}
          className="w-full bg-neutral-800 border border-neutral-700 rounded px-4 py-3 mb-5 outline-none focus:border-white"
        />

        <button
          type="submit"
          disabled={loading}
          className="w-full bg-netflix-red hover:bg-netflix-redDark transition-colors rounded py-3 font-bold disabled:opacity-60"
        >
          {loading ? 'Creating account…' : 'Sign Up'}
        </button>

        <p className="text-gray-400 text-sm mt-6">
          Already have an account?{' '}
          <Link to="/login" className="text-white hover:underline">
            Sign in.
          </Link>
        </p>
      </form>
    </div>
  )
}
