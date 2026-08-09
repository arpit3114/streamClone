import React from 'react'

export default function MovieModal({ movie, onClose, onToggleWatchlist }) {
  if (!movie) return null

  return (
    <div
      className="fixed inset-0 z-50 bg-black/80 flex items-start md:items-center justify-center p-0 md:p-6 overflow-y-auto animate-fade-in"
      onClick={onClose}
    >
      <div
        className="bg-netflix-dark w-full md:max-w-2xl md:rounded-lg overflow-hidden md:my-8"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="relative">
          <img src={movie.backdropUrl} alt={movie.title} className="w-full h-64 md:h-80 object-cover" />
          <div className="absolute inset-0 bg-gradient-to-t from-netflix-dark to-transparent" />
          <button
            onClick={onClose}
            className="absolute top-4 right-4 w-9 h-9 rounded-full bg-black/70 flex items-center justify-center hover:bg-black"
            aria-label="Close"
          >
            ✕
          </button>
          <div className="absolute bottom-6 left-6 right-6">
            <h2 className="text-2xl md:text-4xl font-black mb-4 drop-shadow-lg">{movie.title}</h2>
            <div className="flex gap-3 flex-wrap">
              <button className="flex items-center gap-2 bg-white text-black px-5 py-2 rounded font-bold hover:bg-white/80">
                ▶ Play
              </button>
              <button
                onClick={() => onToggleWatchlist(movie)}
                className="w-10 h-10 rounded-full border-2 border-gray-400 flex items-center justify-center bg-black/40 hover:border-white"
                aria-label="Toggle watchlist"
              >
                {movie.inWatchlist ? '✓' : '+'}
              </button>
            </div>
          </div>
        </div>

        <div className="p-6">
          <div className="flex items-center gap-3 text-sm text-gray-300 mb-4">
            <span className="text-green-400 font-semibold">{Math.round((movie.rating || 0) * 10)}% Match</span>
            <span>{movie.releaseYear}</span>
            <span className="border border-gray-500 px-1.5 text-xs">{movie.maturityRating}</span>
            <span>{movie.duration} min</span>
            <span className="text-gray-400">{movie.genre}</span>
          </div>
          <p className="text-gray-200 leading-relaxed">{movie.description}</p>
        </div>
      </div>
    </div>
  )
}
