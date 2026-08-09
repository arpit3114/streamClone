import React from 'react'

export default function Hero({ movie, onPlay, onMoreInfo }) {
  if (!movie) return null

  return (
    <div className="relative h-[56vw] max-h-[85vh] min-h-[420px] w-full text-white">
      <img
        src={movie.backdropUrl}
        alt={movie.title}
        className="absolute inset-0 w-full h-full object-cover"
      />
      <div className="absolute inset-0 bg-gradient-to-t from-netflix-black via-netflix-black/20 to-transparent" />
      <div className="absolute inset-0 bg-gradient-to-r from-netflix-black/80 via-transparent to-transparent" />

      <div className="relative z-10 flex flex-col justify-end h-full px-4 md:px-12 pb-20 max-w-2xl">
        <h1 className="text-3xl md:text-6xl font-black drop-shadow-lg mb-4">{movie.title}</h1>
        <div className="flex items-center gap-3 text-sm text-gray-200 mb-3">
          <span className="text-green-400 font-semibold">{Math.round((movie.rating || 0) * 10)}% Match</span>
          <span>{movie.releaseYear}</span>
          <span className="border border-gray-400 px-1.5 text-xs">{movie.maturityRating}</span>
          <span>{movie.duration} min</span>
        </div>
        <p className="text-sm md:text-lg text-gray-100 mb-6 line-clamp-3 drop-shadow">
          {movie.description}
        </p>
        <div className="flex gap-3">
          <button
            onClick={() => onPlay?.(movie)}
            className="flex items-center gap-2 bg-white text-black px-6 py-2.5 rounded font-bold hover:bg-white/80 transition-colors"
          >
            ▶ Play
          </button>
          <button
            onClick={() => onMoreInfo?.(movie)}
            className="flex items-center gap-2 bg-gray-500/40 backdrop-blur px-6 py-2.5 rounded font-bold hover:bg-gray-500/60 transition-colors"
          >
            ⓘ More Info
          </button>
        </div>
      </div>
    </div>
  )
}
