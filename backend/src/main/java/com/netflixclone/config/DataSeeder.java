package com.netflixclone.config;

import com.netflixclone.model.Movie;
import com.netflixclone.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds demo movies for local development with the H2 in-memory database.
 * When running against PostgreSQL, the schema and seed data come from
 * db/init/01-schema.sql and db/init/02-seed.sql instead (see docker-compose.yml),
 * so this runner is scoped to the "h2" profile only.
 */
@Component
@Profile("h2")
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final MovieRepository movieRepository;

    @Override
    public void run(String... args) {
        if (movieRepository.count() > 0) {
            return;
        }

        List<Movie> movies = List.of(
            movie("Crimson Horizon", "A rogue astronaut races against time to stop a rogue satellite from colliding with Earth.", "Trending Now", "Sci-Fi", 2023, 8.4, 128, true, 101),
            movie("The Last Ember", "A retired detective is pulled back into the game when a cold case reopens.", "Trending Now", "Thriller", 2022, 7.9, 112, false, 102),
            movie("Paper Kingdoms", "Two rival origami artists fall for each other during a national competition.", "Trending Now", "Romance", 2023, 7.2, 98, false, 103),
            movie("Iron Tide", "A dieselpunk naval crew defends the last free port from an empire of machines.", "Trending Now", "Action", 2021, 8.1, 134, false, 104),
            movie("Nocturne Avenue", "A jazz pianist uncovers a decades-old conspiracy hidden in sheet music.", "Trending Now", "Mystery", 2020, 7.6, 121, false, 105),
            movie("Glasswing", "A whistleblower trades her old life for a new identity, until the past finds her anyway.", "Trending Now", "Thriller", 2023, 7.8, 115, false, 106),
            movie("Salt & Static", "A lighthouse keeper's quiet routine breaks when a stranger washes ashore with no memory.", "Trending Now", "Drama", 2022, 7.4, 108, false, 107),
            movie("The Cartographer", "A mapmaker chasing a mythical valley discovers the terrain keeps rewriting itself.", "Trending Now", "Adventure", 2021, 7.6, 124, false, 108),
            movie("Undertow", "A marine biologist investigates strange readings from a trench no submarine has survived.", "Trending Now", "Mystery", 2020, 7.3, 101, false, 109),

            movie("Vertex", "An elite squad infiltrates a floating fortress to stop a global cyberattack.", "Action", "Action", 2023, 8.0, 118, true, 201),
            movie("Blacktop Fury", "Street racers band together to take down a corrupt syndicate.", "Action", "Action", 2019, 6.9, 104, false, 202),
            movie("Steel Requiem", "A disgraced soldier is given one last mission to redeem his name.", "Action", "Action", 2022, 7.4, 129, false, 203),
            movie("Shadow Protocol", "A covert operative goes rogue after discovering her agency's true agenda.", "Action", "Action", 2021, 7.8, 115, false, 204),
            movie("Ashfall", "Survivors band together after a supervolcano reshapes the world overnight.", "Action", "Action", 2020, 7.1, 141, false, 205),
            movie("Redline", "A getaway driver is pulled out of retirement for one impossible job.", "Action", "Action", 2023, 7.5, 112, false, 206),
            movie("Warhorse", "A mercenary crew is hired to escort a convoy through a city under siege.", "Action", "Action", 2022, 7.2, 119, false, 207),
            movie("The Breach", "A demolitions expert races to defuse a plot targeting the world's tallest dam.", "Action", "Action", 2021, 7.7, 127, false, 208),
            movie("Nightfall Company", "An elite unit goes dark after their extraction point is compromised.", "Action", "Action", 2020, 6.8, 109, false, 209),

            movie("Love, Reimagined", "Two strangers keep meeting in parallel timelines of the same city.", "Romantic Comedies", "Romance", 2023, 7.3, 102, false, 301),
            movie("The Wedding Detour", "A wedding planner falls for the best man she's sworn to keep at arm's length.", "Romantic Comedies", "Romance", 2022, 6.8, 96, false, 302),
            movie("Coffee & Constellations", "An astronomer and a barista discover they're better together than apart.", "Romantic Comedies", "Romance", 2021, 7.0, 99, false, 303),
            movie("Second Draft", "A novelist rewrites her love life one chapter at a time.", "Romantic Comedies", "Romance", 2020, 6.5, 93, false, 304),
            movie("Meet Cute Disaster", "A wedding photographer keeps crashing into the same disaster-prone stranger.", "Romantic Comedies", "Romance", 2023, 6.7, 94, false, 305),
            movie("The Rebound Plan", "Two exes agree to fake-date their way through the holidays, with predictable complications.", "Romantic Comedies", "Romance", 2022, 6.9, 97, false, 306),
            movie("Ferris Wheel", "A carnival ride operator and a traveling artist fall for each other one summer at a time.", "Romantic Comedies", "Romance", 2021, 7.1, 92, false, 307),
            movie("Notes App Love", "A ghostwriter falls for the client whose love letters she's been secretly writing.", "Romantic Comedies", "Romance", 2020, 6.4, 89, false, 308),
            movie("Sublet", "Two strangers who accidentally double-book the same apartment decide to share it.", "Romantic Comedies", "Romance", 2023, 6.8, 96, false, 309),

            movie("The Hollow House", "A family moves into a house that remembers everyone who's ever lived there.", "Horror", "Horror", 2023, 7.7, 108, false, 401),
            movie("Static", "A radio host starts receiving broadcasts from a town that no longer exists.", "Horror", "Horror", 2022, 7.5, 97, false, 402),
            movie("Wither", "Botanists studying a remote island find a plant that shouldn't exist.", "Horror", "Horror", 2021, 6.7, 101, false, 403),
            movie("Night Market", "Vendors at a midnight market aren't selling what they seem.", "Horror", "Horror", 2020, 7.2, 94, false, 404),
            movie("The Tenants", "New neighbors in an old building start noticing the walls remember more than they should.", "Horror", "Horror", 2023, 7.4, 103, false, 405),
            movie("Hollow Bell", "A church bell that hasn't rung in decades starts ringing again, once a night.", "Horror", "Horror", 2022, 7.0, 99, false, 406),
            movie("The Understory", "Campers in an ancient forest find their trail markers have started moving on their own.", "Horror", "Horror", 2021, 6.9, 105, false, 407),
            movie("Salt Line", "A coastal town's fishing fleet starts returning empty, and something is following it back.", "Horror", "Horror", 2020, 7.3, 100, false, 408),
            movie("Attic Noise", "A family renovating their new home discovers the attic was never actually empty.", "Horror", "Horror", 2023, 6.6, 90, false, 409),

            movie("Continuum", "A physicist discovers her research has already destroyed one timeline.", "Sci-Fi", "Sci-Fi", 2023, 8.3, 132, false, 501),
            movie("Deep Signal", "First contact goes wrong when the signal turns out to be a warning.", "Sci-Fi", "Sci-Fi", 2022, 7.9, 119, false, 502),
            movie("Terraform", "Colonists on Mars discover the planet is more alive than expected.", "Sci-Fi", "Sci-Fi", 2021, 7.6, 126, false, 503),
            movie("The Recursion", "A programmer realizes their simulation has started simulating them back.", "Sci-Fi", "Sci-Fi", 2020, 7.8, 110, false, 504),
            movie("Halflight", "A colony ship's crew wakes up decades early to find half of them are already there.", "Sci-Fi", "Sci-Fi", 2023, 7.7, 128, false, 505),
            movie("The Divergence", "A scientist must choose which of two timelines to collapse before both collapse on their own.", "Sci-Fi", "Sci-Fi", 2022, 7.5, 121, false, 506),
            movie("Ion Drift", "A salvage crew boards a derelict station that's still broadcasting a decades-old distress call.", "Sci-Fi", "Sci-Fi", 2021, 7.2, 114, false, 507),
            movie("Synthetic Skies", "An AI weather system starts making decisions no one authorized it to make.", "Sci-Fi", "Sci-Fi", 2020, 7.0, 117, false, 508),
            movie("The Last Signal", "A deep-space listening post picks up a message that predates human civilization.", "Sci-Fi", "Sci-Fi", 2023, 7.9, 130, false, 509),

            movie("Punchline", "A washed-up comedian gets one more shot at a legendary club.", "Comedies", "Comedy", 2023, 6.9, 95, false, 601),
            movie("Family Style", "Three siblings reopen their late father's failing restaurant.", "Comedies", "Comedy", 2022, 7.1, 103, false, 602),
            movie("Office Hours", "A chaotic startup tries to survive its own success.", "Comedies", "Comedy", 2021, 6.6, 88, false, 603),
            movie("Roommates", "Four strangers are stuck sharing an apartment that's way too small.", "Comedies", "Comedy", 2020, 6.8, 91, false, 604),
            movie("Group Chat", "Five childhood friends reunite after a group chat mishap outs all their secrets at once.", "Comedies", "Comedy", 2023, 6.5, 87, false, 605),
            movie("The Pitch", "Two rival startup founders are forced to share an office, and eventually an idea.", "Comedies", "Comedy", 2022, 6.7, 93, false, 606),
            movie("Return Policy", "A customer service rep tries to return everything in his life, one department at a time.", "Comedies", "Comedy", 2021, 6.4, 85, false, 607),
            movie("Neighborly", "A retired sitcom star discovers his new neighbors think his fake life was real.", "Comedies", "Comedy", 2020, 6.6, 90, false, 608),
            movie("Potluck", "An apartment building's disastrous potluck becomes the only thing bringing everyone together.", "Comedies", "Comedy", 2023, 6.3, 88, false, 609),

            movie("The Long Way Home", "A war veteran walks across the country to reunite with his daughter.", "Award-Winning Dramas", "Drama", 2023, 8.6, 142, false, 701),
            movie("Glass Ceiling", "An immigrant factory worker fights to unionize her workplace.", "Award-Winning Dramas", "Drama", 2022, 8.2, 124, false, 702),
            movie("Quiet Storm", "A grieving fisherman finds an unlikely bond with a stranded whale.", "Award-Winning Dramas", "Drama", 2021, 8.0, 116, false, 703),
            movie("The Understudy", "An aging actress mentors the young star set to replace her.", "Award-Winning Dramas", "Drama", 2020, 7.9, 122, false, 704),
            movie("Between Stations", "A train conductor's final route becomes a reckoning with everyone he's ever let down.", "Award-Winning Dramas", "Drama", 2023, 8.1, 128, false, 705),
            movie("The Orchard", "Three generations of a farming family fight to keep their land as the world changes around it.", "Award-Winning Dramas", "Drama", 2022, 7.8, 120, false, 706),
            movie("Low Tide", "A former Olympic swimmer confronts the accident that ended her career, twenty years later.", "Award-Winning Dramas", "Drama", 2021, 7.7, 118, false, 707),
            movie("Paper Sons", "Two brothers separated at the border spend a lifetime trying to find their way back to each other.", "Award-Winning Dramas", "Drama", 2020, 8.0, 134, false, 708),
            movie("The Correspondence", "A translator uncovers a decades-old letter that changes everything she thought she knew about her mother.", "Award-Winning Dramas", "Drama", 2023, 7.6, 111, false, 709)
        );

        movieRepository.saveAll(movies);
    }

    private Movie movie(String title, String description, String category, String genre,
                         int year, double rating, int duration, boolean featured, int seed) {
        return Movie.builder()
                .title(title)
                .description(description)
                .posterUrl("https://picsum.photos/seed/" + seed + "/400/600")
                .backdropUrl("https://picsum.photos/seed/" + seed + "b/1280/720")
                .videoUrl("")
                .category(category)
                .genre(genre)
                .releaseYear(year)
                .rating(rating)
                .duration(duration)
                .maturityRating(year % 2 == 0 ? "PG-13" : "R")
                .featured(featured)
                .build();
    }
}
