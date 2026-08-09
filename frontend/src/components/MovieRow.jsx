import React, { useRef } from 'react'
import MovieCard from './MovieCard'

export default function MovieRow({ title, movies, onSelect }) {
  const scrollerRef = useRef(null)

  const scrollBy = (dir) => {
    if (!scrollerRef.current) return
    scrollerRef.current.scrollBy({ left: dir * 800, behavior: 'smooth' })
  }

  if (!movies || movies.length === 0) return null

  return (
    <div className="mb-8 md:mb-10 relative group/row">
      <h2 className="text-lg md:text-2xl font-semibold px-4 md:px-12 mb-2">{title}</h2>

      <button
        onClick={() => scrollBy(-1)}
        className="hidden md:flex items-center justify-center absolute left-0 top-10 bottom-0 w-12 z-20 bg-gradient-to-r from-black/70 to-transparent opacity-0 group-hover/row:opacity-100 transition-opacity"
        aria-label="Scroll left"
      >
        ‹
      </button>

      <div
        ref={scrollerRef}
        className="flex gap-2 md:gap-3 overflow-x-auto px-4 md:px-12 pb-2 row-scroll scroll-smooth [&::-webkit-scrollbar]:hidden"
        style={{ scrollbarWidth: 'none' }}
      >
        {movies.map((movie) => (
          <MovieCard key={movie.id} movie={movie} onClick={onSelect} />
        ))}
      </div>

      <button
        onClick={() => scrollBy(1)}
        className="hidden md:flex items-center justify-center absolute right-0 top-10 bottom-0 w-12 z-20 bg-gradient-to-l from-black/70 to-transparent opacity-0 group-hover/row:opacity-100 transition-opacity"
        aria-label="Scroll right"
      >
        ›
      </button>
    </div>
  )
}
