import React from 'react'

export default function MovieCard({ movie, onClick }) {
  return (
    <button
      onClick={() => onClick(movie)}
      className="relative flex-shrink-0 w-[160px] md:w-[200px] snap-start group text-left"
    >
      <img
        src={movie.posterUrl}
        alt={movie.title}
        loading="lazy"
        className="w-full h-[240px] md:h-[300px] object-cover rounded-md transition-transform duration-300 group-hover:scale-105 group-hover:shadow-2xl group-hover:z-20"
      />
      <div className="absolute inset-0 rounded-md bg-gradient-to-t from-black/90 via-black/10 to-transparent opacity-0 group-hover:opacity-100 transition-opacity duration-300 flex flex-col justify-end p-3">
        <p className="text-sm font-semibold truncate">{movie.title}</p>
        <div className="flex items-center gap-2 text-xs text-gray-300 mt-1">
          <span className="text-green-400 font-semibold">{Math.round((movie.rating || 0) * 10)}%</span>
          <span>{movie.releaseYear}</span>
        </div>
      </div>
      {movie.inWatchlist && (
        <span className="absolute top-2 right-2 bg-netflix-red text-[10px] font-bold px-1.5 py-0.5 rounded">
          LISTED
        </span>
      )}
    </button>
  )
}
