package com.samir.galxplay.shelf

object GalxShelfCatalog {

    private fun m(
        num: Int,
        title: String,
        year: String,
        imdbId: String,
        genres: List<String>,
        rating: String,
        hook: String,
        theme: BookLeatherTheme,
        country: String = "Hollywood"
    ): ShelfBook {
        val wFactors = floatArrayOf(0.96f, 1.06f, 1.00f, 1.12f, 0.94f, 1.04f, 1.08f)
        val hFactors = floatArrayOf(1.00f, 0.94f, 1.05f, 0.97f, 1.03f, 0.92f, 1.01f)
        return ShelfBook(
            id = "mv_${num.toString().padStart(3, '0')}",
            number = num,
            title = title,
            year = year,
            kind = ShelfMediaKind.MOVIE,
            imdbId = imdbId,
            genres = genres,
            ratingHint = rating,
            hook = hook,
            country = country,
            leatherTheme = theme,
            widthFactor = wFactors[num % wFactors.size],
            heightFactor = hFactors[(num * 3) % hFactors.size]
        )
    }

    private fun s(
        num: Int,
        title: String,
        year: String,
        imdbId: String,
        genres: List<String>,
        rating: String,
        hook: String,
        theme: BookLeatherTheme,
        country: String = "International"
    ): ShelfBook {
        val wFactors = floatArrayOf(1.04f, 0.96f, 1.12f, 0.98f, 1.08f, 0.94f)
        val hFactors = floatArrayOf(1.02f, 0.95f, 1.05f, 0.93f, 1.00f, 0.97f)
        return ShelfBook(
            id = "ws_${num.toString().padStart(3, '0')}",
            number = num,
            title = title,
            year = year,
            kind = ShelfMediaKind.SERIES,
            imdbId = imdbId,
            genres = genres,
            ratingHint = rating,
            hook = hook,
            country = country,
            leatherTheme = theme,
            widthFactor = wFactors[num % wFactors.size],
            heightFactor = hFactors[(num * 2) % hFactors.size]
        )
    }

    val movieRacks: List<ShelfRack> by lazy {
        listOf(
            ShelfRack(
                id = "mv_shelf_1",
                title = "Hollywood Classics & Masterpieces",
                rangeLabel = "01 – 15",
                kind = ShelfMediaKind.MOVIE,
                theme = BookLeatherTheme.BURGUNDY,
                books = listOf(
                    m(1, "The Shawshank Redemption", "1994", "tt0111161", listOf("Drama"), "9.3", "Hope survives decades inside Shawshank State Penitentiary.", BookLeatherTheme.BURGUNDY),
                    m(2, "The Godfather", "1972", "tt0068646", listOf("Crime", "Drama"), "9.2", "The aging patriarch of a crime dynasty transfers control to his reluctant son.", BookLeatherTheme.ANTIQUE_BRONZE),
                    m(3, "The Godfather Part II", "1974", "tt0071562", listOf("Crime", "Drama"), "9.0", "Young Vito Corleone's rise parallels Michael's ruthless grip on power.", BookLeatherTheme.BURGUNDY),
                    m(4, "The Dark Knight", "2008", "tt0468569", listOf("Action", "Crime", "Drama"), "9.0", "Batman faces his greatest psychological test against the chaotic Joker.", BookLeatherTheme.CRIMSON_CHARCOAL),
                    m(5, "Forrest Gump", "1994", "tt0109830", listOf("Drama", "Romance"), "8.8", "A kind-hearted man unwittingly shapes decades of American history.", BookLeatherTheme.EMERALD_FOREST),
                    m(6, "Schindler's List", "1993", "tt0108052", listOf("Biography", "Drama", "History"), "9.0", "An industrialist risks everything to save over a thousand lives during the Holocaust.", BookLeatherTheme.CRIMSON_CHARCOAL),
                    m(7, "Pulp Fiction", "1994", "tt0110912", listOf("Crime", "Drama"), "8.9", "Interlocking tales of Los Angeles hitmen, boxers, and a mysterious briefcase.", BookLeatherTheme.ANTIQUE_BRONZE),
                    m(8, "Fight Club", "1999", "tt0137523", listOf("Drama", "Thriller"), "8.8", "An insomniac office worker forms an underground club with a soap salesman.", BookLeatherTheme.BURGUNDY),
                    m(9, "Goodfellas", "1990", "tt0099685", listOf("Biography", "Crime", "Drama"), "8.7", "The exhilarating rise and paranoid fall of mob associate Henry Hill.", BookLeatherTheme.CRIMSON_CHARCOAL),
                    m(10, "The Green Mile", "1999", "tt0120689", listOf("Crime", "Drama", "Fantasy"), "8.6", "Death row guards discover a gentle giant with a miraculous gift.", BookLeatherTheme.EMERALD_FOREST),
                    m(11, "The Silence of the Lambs", "1991", "tt0102926", listOf("Crime", "Drama", "Thriller"), "8.6", "A young FBI trainee seeks cannibal Dr. Hannibal Lecter's insight to catch a killer.", BookLeatherTheme.BURGUNDY),
                    m(12, "Se7en", "1995", "tt0114369", listOf("Crime", "Drama", "Mystery"), "8.6", "Two detectives hunt a methodical killer using the seven deadly sins.", BookLeatherTheme.CRIMSON_CHARCOAL),
                    m(13, "The Departed", "2006", "tt0407887", listOf("Crime", "Drama", "Thriller"), "8.5", "An undercover cop and a mob mole race to expose each other in Boston.", BookLeatherTheme.MIDNIGHT_TEAL),
                    m(14, "The Prestige", "2006", "tt0482571", listOf("Drama", "Mystery", "Sci-Fi"), "8.5", "Two rival Victorian magicians push obsession to deadly illusions.", BookLeatherTheme.ROYAL_INDIGO),
                    m(15, "The Truman Show", "1998", "tt0120382", listOf("Comedy", "Drama"), "8.2", "A man slowly realizes his entire idyllic life is a 24/7 television set.", BookLeatherTheme.MIDNIGHT_TEAL)
                )
            ),
            ShelfRack(
                id = "mv_shelf_2",
                title = "Sci-Fi & Mind-Blowing Movies",
                rangeLabel = "16 – 30",
                kind = ShelfMediaKind.MOVIE,
                theme = BookLeatherTheme.MIDNIGHT_TEAL,
                books = listOf(
                    m(16, "Interstellar", "2014", "tt0816692", listOf("Adventure", "Drama", "Sci-Fi"), "8.7", "Explorers travel through a wormhole across time and gravity to save humanity.", BookLeatherTheme.MIDNIGHT_TEAL),
                    m(17, "Inception", "2010", "tt1375666", listOf("Action", "Adventure", "Sci-Fi"), "8.8", "A skilled thief attempts the impossible: planting an idea deep inside a dream.", BookLeatherTheme.ROYAL_INDIGO),
                    m(18, "The Matrix", "1999", "tt0133093", listOf("Action", "Sci-Fi"), "8.7", "A hacker discovers reality is a simulated prison built by machines.", BookLeatherTheme.EMERALD_FOREST),
                    m(19, "Arrival", "2016", "tt2543164", listOf("Drama", "Mystery", "Sci-Fi"), "7.9", "A linguist decodes an alien language that reshapes how she experiences time.", BookLeatherTheme.MIDNIGHT_TEAL),
                    m(20, "Blade Runner", "1982", "tt0083658", listOf("Action", "Drama", "Sci-Fi"), "8.1", "A neon-soaked hunt for rogue androids questioning what it means to be human.", BookLeatherTheme.CRIMSON_CHARCOAL),
                    m(21, "Blade Runner 2049", "2017", "tt1856101", listOf("Action", "Drama", "Sci-Fi"), "8.0", "A new blade runner unearths a buried secret that could shatter society.", BookLeatherTheme.ANTIQUE_BRONZE),
                    m(22, "Dune", "2021", "tt1160419", listOf("Action", "Adventure", "Sci-Fi"), "8.0", "Paul Atreides journeys to the deadliest desert planet to secure his family's destiny.", BookLeatherTheme.ANTIQUE_BRONZE),
                    m(23, "Dune: Part Two", "2024", "tt15239678", listOf("Action", "Adventure", "Sci-Fi"), "8.5", "Paul unites with the Fremen on a mythic warpath across Arrakis.", BookLeatherTheme.ANTIQUE_BRONZE),
                    m(24, "2001: A Space Odyssey", "1968", "tt0062622", listOf("Adventure", "Sci-Fi"), "8.3", "A mysterious monolith guides humanity from dawn of man to Jupiter and HAL 9000.", BookLeatherTheme.ROYAL_INDIGO),
                    m(25, "The Martian", "2015", "tt3659388", listOf("Adventure", "Drama", "Sci-Fi"), "8.0", "Stranded alone on Mars, an astronaut uses pure science to survive.", BookLeatherTheme.BURGUNDY),
                    m(26, "Edge of Tomorrow", "2014", "tt1631867", listOf("Action", "Adventure", "Sci-Fi"), "7.9", "A soldier relives the same brutal alien invasion day until he masters survival.", BookLeatherTheme.MIDNIGHT_TEAL),
                    m(27, "Predestination", "2014", "tt2397535", listOf("Action", "Drama", "Sci-Fi"), "7.4", "A temporal agent's final assignment twists into the ultimate time-loop paradox.", BookLeatherTheme.CRIMSON_CHARCOAL),
                    m(28, "Ex Machina", "2014", "tt0470752", listOf("Drama", "Sci-Fi", "Thriller"), "7.7", "A programmer evaluates the true consciousness of a captivating humanoid AI.", BookLeatherTheme.MIDNIGHT_TEAL),
                    m(29, "Gravity", "2013", "tt1454468", listOf("Drama", "Sci-Fi", "Thriller"), "7.7", "Two astronauts fight for breath and home after debris destroys their shuttle.", BookLeatherTheme.ROYAL_INDIGO),
                    m(30, "Everything Everywhere All at Once", "2022", "tt6710474", listOf("Action", "Adventure", "Sci-Fi"), "7.8", "A laundromat owner leaps across wild multiverses to reconnect with her daughter.", BookLeatherTheme.BURGUNDY)
                )
            ),
            ShelfRack(
                id = "mv_shelf_3",
                title = "Action, Adventure & Fantasy",
                rangeLabel = "31 – 45",
                kind = ShelfMediaKind.MOVIE,
                theme = BookLeatherTheme.ANTIQUE_BRONZE,
                books = listOf(
                    m(31, "Gladiator", "2000", "tt0172495", listOf("Action", "Adventure", "Drama"), "8.5", "A betrayed Roman general rises from the arena to avenge his family.", BookLeatherTheme.ANTIQUE_BRONZE),
                    m(32, "Mad Max: Fury Road", "2015", "tt1392190", listOf("Action", "Adventure", "Sci-Fi"), "8.1", "A relentless desert chase of rebellion, fire, and survival across the Wasteland.", BookLeatherTheme.BURGUNDY),
                    m(33, "The Lord of the Rings: The Fellowship of the Ring", "2001", "tt0120737", listOf("Action", "Adventure", "Fantasy"), "8.9", "A humble hobbit and eight companions set out to destroy the One Ring.", BookLeatherTheme.EMERALD_FOREST),
                    m(34, "The Lord of the Rings: The Two Towers", "2002", "tt0167261", listOf("Action", "Adventure", "Fantasy"), "8.8", "A fractured Fellowship battles dark armies while Frodo nears Mordor.", BookLeatherTheme.ANTIQUE_BRONZE),
                    m(35, "The Lord of the Rings: The Return of the King", "2003", "tt0167260", listOf("Action", "Adventure", "Fantasy"), "9.0", "Middle-earth makes its final stand as the Ring reaches Mount Doom.", BookLeatherTheme.BURGUNDY),
                    m(36, "Pirates of the Caribbean: The Curse of the Black Pearl", "2003", "tt0325980", listOf("Action", "Adventure", "Fantasy"), "8.1", "Eccentric Captain Jack Sparrow sails against a cursed crew of undead pirates.", BookLeatherTheme.MIDNIGHT_TEAL),
                    m(37, "Avatar", "2009", "tt0499549", listOf("Action", "Adventure", "Sci-Fi"), "7.9", "A marine on alien moon Pandora is torn between orders and a new home.", BookLeatherTheme.MIDNIGHT_TEAL),
                    m(38, "Avatar: The Way of Water", "2022", "tt1630029", listOf("Action", "Adventure", "Sci-Fi"), "7.5", "Jake Sully's family seeks refuge among Pandora's ocean reef clans.", BookLeatherTheme.ROYAL_INDIGO),
                    m(39, "Jurassic Park", "1993", "tt0107290", listOf("Action", "Adventure", "Sci-Fi"), "8.2", "A cloned dinosaur island theme park spirals into breathtaking chaos.", BookLeatherTheme.EMERALD_FOREST),
                    m(40, "King Kong", "2005", "tt0360717", listOf("Action", "Adventure", "Drama"), "7.2", "A film crew ventures to Skull Island and encounters a legendary giant ape.", BookLeatherTheme.CRIMSON_CHARCOAL),
                    m(41, "The Mummy", "1999", "tt0120616", listOf("Action", "Adventure", "Fantasy"), "7.1", "Treasure hunters accidentally awaken a cursed ancient Egyptian high priest.", BookLeatherTheme.ANTIQUE_BRONZE),
                    m(42, "Braveheart", "1995", "tt0112573", listOf("Biography", "Drama", "History"), "8.3", "Scottish warrior William Wallace leads a fierce uprising for freedom.", BookLeatherTheme.ROYAL_INDIGO),
                    m(43, "300", "2006", "tt0416449", listOf("Action", "Drama"), "7.6", "King Leonidas and 300 Spartans hold Thermopylae against a vast Persian empire.", BookLeatherTheme.BURGUNDY),
                    m(44, "Top Gun: Maverick", "2022", "tt1745960", listOf("Action", "Drama"), "8.2", "A legendary naval aviator trains elite pilots for an impossible canyon mission.", BookLeatherTheme.MIDNIGHT_TEAL),
                    m(45, "The Revenant", "2015", "tt1663202", listOf("Action", "Adventure", "Drama"), "8.0", "Left for dead in the frozen wilderness, a frontiersman claws his way back.", BookLeatherTheme.CRIMSON_CHARCOAL)
                )
            ),
            ShelfRack(
                id = "mv_shelf_4",
                title = "Superhero & Comic Book Movies",
                rangeLabel = "46 – 60",
                kind = ShelfMediaKind.MOVIE,
                theme = BookLeatherTheme.ROYAL_INDIGO,
                books = listOf(
                    m(46, "Avengers: Infinity War", "2018", "tt4154756", listOf("Action", "Adventure", "Sci-Fi"), "8.4", "Earth's heroes unite across the cosmos to stop Thanos from collecting the Stones.", BookLeatherTheme.ROYAL_INDIGO),
                    m(47, "Avengers: Endgame", "2019", "tt4154796", listOf("Action", "Adventure", "Drama"), "8.4", "The surviving Avengers risk a time heist to reverse the universe's greatest loss.", BookLeatherTheme.BURGUNDY),
                    m(48, "Iron Man", "2008", "tt0371746", listOf("Action", "Adventure", "Sci-Fi"), "7.9", "Captive billionaire Tony Stark forges an armored suit and a heroic new purpose.", BookLeatherTheme.ANTIQUE_BRONZE),
                    m(49, "Captain America: The Winter Soldier", "2014", "tt1843866", listOf("Action", "Adventure", "Sci-Fi"), "7.7", "Steve Rogers uncovers a shadow conspiracy inside S.H.I.E.L.D. and faces a ghost.", BookLeatherTheme.MIDNIGHT_TEAL),
                    m(50, "Guardians of the Galaxy", "2014", "tt2015381", listOf("Action", "Adventure", "Comedy"), "8.0", "A band of cosmic misfits rallies around a stolen orb and a classic mixtape.", BookLeatherTheme.ROYAL_INDIGO),
                    m(51, "Spider-Man 2", "2004", "tt0316654", listOf("Action", "Adventure", "Sci-Fi"), "7.5", "Peter Parker wrestles with personal sacrifice as Doctor Octopus threatens New York.", BookLeatherTheme.BURGUNDY),
                    m(52, "Spider-Man: No Way Home", "2021", "tt10872600", listOf("Action", "Adventure", "Fantasy"), "8.2", "A fractured spell pulls iconic villains and allies across the Spider-Man multiverse.", BookLeatherTheme.ROYAL_INDIGO),
                    m(53, "Spider-Man: Into the Spider-Verse", "2018", "tt4633694", listOf("Animation", "Action", "Adventure"), "8.4", "Teenager Miles Morales takes a leap of faith alongside Spider-heroes from other worlds.", BookLeatherTheme.CRIMSON_CHARCOAL),
                    m(54, "Spider-Man: Across the Spider-Verse", "2023", "tt9362722", listOf("Animation", "Action", "Adventure"), "8.6", "Miles challenges an elite Spider-Society to write his own destiny.", BookLeatherTheme.BURGUNDY),
                    m(55, "Logan", "2017", "tt3315342", listOf("Action", "Drama", "Sci-Fi"), "8.1", "A weary Wolverine makes one last brutal run to protect a young mutant.", BookLeatherTheme.CRIMSON_CHARCOAL),
                    m(56, "X-Men: Days of Future Past", "2014", "tt1877832", listOf("Action", "Adventure", "Sci-Fi"), "7.9", "Wolverine's mind is sent back to 1973 to prevent a mutant-hunting apocalypse.", BookLeatherTheme.MIDNIGHT_TEAL),
                    m(57, "Joker", "2019", "tt7286456", listOf("Crime", "Drama", "Thriller"), "8.4", "A lonely comedian's slow descent sparks an anarchic movement in Gotham.", BookLeatherTheme.EMERALD_FOREST),
                    m(58, "The Batman", "2022", "tt1877830", listOf("Action", "Crime", "Drama"), "7.8", "In his second year, Batman follows the Riddler's grim clues into Gotham's corruption.", BookLeatherTheme.CRIMSON_CHARCOAL),
                    m(59, "Deadpool", "2016", "tt1431045", listOf("Action", "Comedy"), "8.0", "A wisecracking mercenary with accelerated healing hunts the man who ruined his life.", BookLeatherTheme.BURGUNDY),
                    m(60, "Deadpool & Wolverine", "2024", "tt6263850", listOf("Action", "Adventure", "Comedy"), "7.6", "Deadpool teams up with a reluctant Wolverine to rescue his timeline.", BookLeatherTheme.ANTIQUE_BRONZE)
                )
            ),
            ShelfRack(
                id = "mv_shelf_5",
                title = "Mystery, Thriller & Crime",
                rangeLabel = "61 – 75",
                kind = ShelfMediaKind.MOVIE,
                theme = BookLeatherTheme.CRIMSON_CHARCOAL,
                books = listOf(
                    m(61, "Shutter Island", "2010", "tt1130884", listOf("Mystery", "Thriller"), "8.2", "A U.S. Marshal investigates a vanished patient at a stormy island asylum.", BookLeatherTheme.CRIMSON_CHARCOAL),
                    m(62, "The Usual Suspects", "1995", "tt0114814", listOf("Crime", "Drama", "Mystery"), "8.5", "A lone survivor recounts a twisted heist orchestrated by the mythic Keyser Söze.", BookLeatherTheme.ROYAL_INDIGO),
                    m(63, "Gone Girl", "2014", "tt2267998", listOf("Drama", "Mystery", "Thriller"), "8.1", "A wife's sudden disappearance turns a marriage into a razor-sharp media circus.", BookLeatherTheme.BURGUNDY),
                    m(64, "Prisoners", "2013", "tt1392214", listOf("Crime", "Drama", "Mystery"), "8.2", "When two girls vanish, a desperate father crosses every moral line to find them.", BookLeatherTheme.CRIMSON_CHARCOAL),
                    m(65, "Memento", "2000", "tt0209144", listOf("Mystery", "Thriller"), "8.4", "A man with short-term memory loss hunts his wife's killer in reverse time.", BookLeatherTheme.MIDNIGHT_TEAL),
                    m(66, "The Sixth Sense", "1999", "tt0167404", listOf("Drama", "Mystery", "Thriller"), "8.2", "A child psychologist helps a frightened boy who communicates with the dead.", BookLeatherTheme.ROYAL_INDIGO),
                    m(67, "Zodiac", "2007", "tt0443706", listOf("Crime", "Drama", "Mystery"), "7.7", "A cartoonist and detectives become consumed by San Francisco's cryptic killer.", BookLeatherTheme.ANTIQUE_BRONZE),
                    m(68, "Knives Out", "2019", "tt8946378", listOf("Comedy", "Crime", "Drama"), "7.9", "Detective Benoit Blanc untangles a greedy family after a crime novelist's death.", BookLeatherTheme.BURGUNDY),
                    m(69, "The Girl with the Dragon Tattoo", "2011", "tt1568346", listOf("Crime", "Drama", "Mystery"), "7.8", "A disgraced journalist and a fierce hacker probe a forty-year-old disappearance.", BookLeatherTheme.CRIMSON_CHARCOAL),
                    m(70, "No Country for Old Men", "2007", "tt0477348", listOf("Crime", "Drama", "Thriller"), "8.2", "Stolen cartel cash unleashes an unstoppable hitman across the Texas desert.", BookLeatherTheme.ANTIQUE_BRONZE),
                    m(71, "Nightcrawler", "2014", "tt2872718", listOf("Crime", "Drama", "Thriller"), "7.8", "An ambitious loner films L.A. crime scenes and starts shaping the news himself.", BookLeatherTheme.CRIMSON_CHARCOAL),
                    m(72, "The Wolf of Wall Street", "2013", "tt0993846", listOf("Biography", "Comedy", "Crime"), "8.2", "The outrageous rise and federal downfall of Wall Street broker Jordan Belfort.", BookLeatherTheme.EMERALD_FOREST),
                    m(73, "The Social Network", "2010", "tt1285016", listOf("Biography", "Drama"), "7.8", "Ambition, betrayal, and lawsuits collide behind the birth of Facebook.", BookLeatherTheme.MIDNIGHT_TEAL),
                    m(74, "Whiplash", "2014", "tt2582802", listOf("Drama", "Music"), "8.5", "A driven young drummer endures a ferocious conductor in pursuit of greatness.", BookLeatherTheme.ANTIQUE_BRONZE),
                    m(75, "Memories of Murder", "2003", "tt0353969", listOf("Crime", "Drama", "Mystery"), "8.1", "Provincial Korean detectives struggle to stop a haunting real-life serial killer.", BookLeatherTheme.BURGUNDY, country = "Korean")
                )
            ),
            ShelfRack(
                id = "mv_shelf_6",
                title = "Animation & Anime Movies",
                rangeLabel = "76 – 90",
                kind = ShelfMediaKind.MOVIE,
                theme = BookLeatherTheme.EMERALD_FOREST,
                books = listOf(
                    m(76, "Your Name", "2016", "tt5311514", listOf("Animation", "Drama", "Fantasy"), "8.4", "Two teens mysteriously swap bodies across distance and time before a comet falls.", BookLeatherTheme.ROYAL_INDIGO, country = "Japanese"),
                    m(77, "Spirited Away", "2001", "tt0245429", listOf("Animation", "Adventure", "Family"), "8.6", "A young girl enters a wondrous spirit bathhouse to rescue her transformed parents.", BookLeatherTheme.EMERALD_FOREST, country = "Japanese"),
                    m(78, "A Silent Voice", "2016", "tt5323662", listOf("Animation", "Drama"), "8.1", "A former bully seeks redemption from the deaf classmate he once hurt.", BookLeatherTheme.MIDNIGHT_TEAL, country = "Japanese"),
                    m(79, "Princess Mononoke", "1997", "tt0119698", listOf("Animation", "Action", "Adventure"), "8.3", "A cursed prince is caught in an epic clash between forest gods and human industry.", BookLeatherTheme.EMERALD_FOREST, country = "Japanese"),
                    m(80, "Howl's Moving Castle", "2004", "tt0347149", listOf("Animation", "Adventure", "Family"), "8.2", "A cursed young woman finds magic and love aboard a wizard's walking castle.", BookLeatherTheme.ANTIQUE_BRONZE, country = "Japanese"),
                    m(81, "Grave of the Fireflies", "1988", "tt0095327", listOf("Animation", "Drama", "War"), "8.5", "A brother and little sister cling to hope in wartime Japan.", BookLeatherTheme.BURGUNDY, country = "Japanese"),
                    m(82, "Weathering with You", "2019", "tt9426210", listOf("Animation", "Drama", "Fantasy"), "7.5", "A runaway boy in rainy Tokyo meets a girl who can part the clouds with a prayer.", BookLeatherTheme.MIDNIGHT_TEAL, country = "Japanese"),
                    m(83, "Suzume", "2022", "tt16428256", listOf("Animation", "Action", "Adventure"), "7.6", "A teenage girl journeys across Japan closing mysterious doors that unleash quakes.", BookLeatherTheme.ROYAL_INDIGO, country = "Japanese"),
                    m(84, "Coco", "2017", "tt2380307", listOf("Animation", "Adventure", "Family"), "8.4", "A young musician crosses into the vibrant Land of the Dead to uncover family truth.", BookLeatherTheme.ANTIQUE_BRONZE),
                    m(85, "WALL-E", "2008", "tt0910970", listOf("Animation", "Adventure", "Family"), "8.4", "A lonely trash-compacting robot sparks humanity's journey back to Earth.", BookLeatherTheme.MIDNIGHT_TEAL),
                    m(86, "Up", "2009", "tt1049413", listOf("Animation", "Adventure", "Comedy"), "8.3", "A widower ties thousands of balloons to his house to fulfill a lifelong promise.", BookLeatherTheme.EMERALD_FOREST),
                    m(87, "Toy Story", "1995", "tt0114709", listOf("Animation", "Adventure", "Comedy"), "8.3", "Woody and Buzz Lightyear turn rivalry into friendship to find their way back to Andy.", BookLeatherTheme.ROYAL_INDIGO),
                    m(88, "Ratatouille", "2007", "tt0382932", listOf("Animation", "Adventure", "Comedy"), "8.1", "A Parisian rat with a gourmet palate proves anyone can cook.", BookLeatherTheme.BURGUNDY),
                    m(89, "The Lion King", "1994", "tt0110357", listOf("Animation", "Adventure", "Drama"), "8.5", "Exiled prince Simba must confront his past and reclaim the Pride Lands.", BookLeatherTheme.ANTIQUE_BRONZE),
                    m(90, "Finding Nemo", "2003", "tt0266543", listOf("Animation", "Adventure", "Comedy"), "8.2", "A cautious clownfish crosses the vast ocean with Dory to rescue his son.", BookLeatherTheme.MIDNIGHT_TEAL)
                )
            ),
            ShelfRack(
                id = "mv_shelf_7",
                title = "World Cinema & Other Must-Watch",
                rangeLabel = "91 – 100",
                kind = ShelfMediaKind.MOVIE,
                theme = BookLeatherTheme.ANTIQUE_BRONZE,
                books = listOf(
                    m(91, "Parasite", "2019", "tt6751668", listOf("Drama", "Thriller"), "8.5", "A struggling family infiltrates a wealthy Seoul household with razor-sharp wit.", BookLeatherTheme.CRIMSON_CHARCOAL, country = "Korean"),
                    m(92, "Life Is Beautiful", "1997", "tt0118799", listOf("Comedy", "Drama", "Romance"), "8.6", "A father uses boundless imagination to shield his young son from camp horrors.", BookLeatherTheme.ANTIQUE_BRONZE, country = "Italian"),
                    m(93, "The Intouchables", "2011", "tt1675434", listOf("Biography", "Comedy", "Drama"), "8.5", "An unlikely friendship transforms the lives of a quadriplegic aristocrat and his caregiver.", BookLeatherTheme.MIDNIGHT_TEAL, country = "French"),
                    m(94, "3 Idiots", "2009", "tt1187043", listOf("Comedy", "Drama"), "8.4", "Two friends search for their brilliant college mate who taught them to chase excellence.", BookLeatherTheme.EMERALD_FOREST, country = "Indian"),
                    m(95, "Dangal", "2016", "tt5074352", listOf("Action", "Biography", "Drama"), "8.3", "A former wrestler trains his daughters to become world-class champions.", BookLeatherTheme.ANTIQUE_BRONZE, country = "Indian"),
                    m(96, "RRR", "2022", "tt8178634", listOf("Action", "Drama"), "7.8", "Two legendary Indian revolutionaries forge an explosive brotherhood against empire.", BookLeatherTheme.BURGUNDY, country = "Indian"),
                    m(97, "Drishyam", "2013", "tt3417422", listOf("Crime", "Drama", "Thriller"), "8.3", "A movie-loving father constructs an airtight alibi to protect his family.", BookLeatherTheme.CRIMSON_CHARCOAL, country = "Indian"),
                    m(98, "Andhadhun", "2018", "tt8108198", listOf("Crime", "Mystery", "Thriller"), "8.2", "A supposedly blind pianist witnesses a murder and gets tangled in wild twists.", BookLeatherTheme.ROYAL_INDIGO, country = "Indian"),
                    m(99, "Cinema Paradiso", "1988", "tt0095765", listOf("Drama", "Romance"), "8.5", "A filmmaker recalls his childhood love for movies and a wise Sicilian projectionist.", BookLeatherTheme.BURGUNDY, country = "Italian"),
                    m(100, "12 Angry Men", "1957", "tt0050083", listOf("Crime", "Drama"), "9.0", "One skeptical juror forces eleven others to confront bias inside a sweltering room.", BookLeatherTheme.ANTIQUE_BRONZE, country = "American")
                )
            )
        )
    }

    val seriesRacks: List<ShelfRack> by lazy {
        listOf(
            ShelfRack(
                id = "ws_shelf_1",
                title = "International Masterpieces",
                rangeLabel = "01 – 10",
                kind = ShelfMediaKind.SERIES,
                theme = BookLeatherTheme.BURGUNDY,
                books = listOf(
                    s(1, "Breaking Bad", "2008-2013", "tt0903747", listOf("Crime", "Drama", "Thriller"), "9.5", "A chemistry teacher enters the world of crime.", BookLeatherTheme.EMERALD_FOREST),
                    s(2, "Game of Thrones", "2011-2019", "tt0944947", listOf("Fantasy", "Drama"), "9.2", "Power, betrayal and war over the Iron Throne.", BookLeatherTheme.BURGUNDY),
                    s(3, "Dark", "2017-2020", "tt5753856", listOf("Sci-Fi", "Mystery"), "8.7", "A missing child reveals a time-spanning mystery.", BookLeatherTheme.CRIMSON_CHARCOAL),
                    s(4, "Peaky Blinders", "2013-2022", "tt2442560", listOf("Crime", "Historical"), "8.8", "The Shelby family builds a criminal empire.", BookLeatherTheme.ANTIQUE_BRONZE),
                    s(5, "Chernobyl", "2019", "tt7366338", listOf("Historical", "Drama"), "9.3", "A gripping account of the nuclear disaster.", BookLeatherTheme.MIDNIGHT_TEAL),
                    s(6, "Sherlock", "2010-2017", "tt1475582", listOf("Mystery", "Crime"), "9.1", "Sherlock Holmes solves extraordinary cases in modern London.", BookLeatherTheme.ROYAL_INDIGO),
                    s(7, "Stranger Things", "2016-2025", "tt4574334", listOf("Sci-Fi", "Horror"), "8.7", "Friends confront supernatural forces in their town.", BookLeatherTheme.BURGUNDY),
                    s(8, "The Sopranos", "1999-2007", "tt0141842", listOf("Crime", "Drama"), "9.2", "A mob boss balances family life and organised crime.", BookLeatherTheme.CRIMSON_CHARCOAL),
                    s(9, "Mr. Robot", "2015-2019", "tt4158110", listOf("Tech", "Thriller"), "8.5", "A hacker is drawn into a dangerous conspiracy.", BookLeatherTheme.MIDNIGHT_TEAL),
                    s(10, "Band of Brothers", "2001", "tt0185906", listOf("War", "Historical"), "9.4", "The experiences of soldiers during World War II.", BookLeatherTheme.ANTIQUE_BRONZE)
                )
            ),
            ShelfRack(
                id = "ws_shelf_2",
                title = "More International Essentials",
                rangeLabel = "11 – 20",
                kind = ShelfMediaKind.SERIES,
                theme = BookLeatherTheme.MIDNIGHT_TEAL,
                books = listOf(
                    s(11, "Better Call Saul", "2015-2022", "tt3032476", listOf("Crime", "Drama"), "9.0", "The transformation of Jimmy McGill into Saul Goodman.", BookLeatherTheme.ANTIQUE_BRONZE),
                    s(12, "The Wire", "2002-2008", "tt0306414", listOf("Crime", "Drama"), "9.3", "A layered portrait of crime and policing in Baltimore.", BookLeatherTheme.CRIMSON_CHARCOAL),
                    s(13, "Severance", "2022-", "tt11280740", listOf("Sci-Fi", "Mystery"), "8.7", "Employees separate their work and personal memories.", BookLeatherTheme.MIDNIGHT_TEAL),
                    s(14, "Black Mirror", "2011-", "tt2085059", listOf("Sci-Fi", "Anthology"), "8.7", "Stories about technology and its unsettling possibilities.", BookLeatherTheme.ROYAL_INDIGO),
                    s(15, "Succession", "2018-2023", "tt7660850", listOf("Drama", "Satire"), "8.8", "A powerful family fights over its business empire.", BookLeatherTheme.BURGUNDY),
                    s(16, "The Last of Us", "2023-", "tt3581920", listOf("Post-apocalyptic", "Drama"), "8.7", "Two survivors travel through a devastated world.", BookLeatherTheme.EMERALD_FOREST),
                    s(17, "Fargo", "2014-", "tt2802850", listOf("Crime", "Anthology"), "8.9", "Tales of crime, deception and dark comedy.", BookLeatherTheme.BURGUNDY),
                    s(18, "Mindhunter", "2017-2019", "tt5290382", listOf("Crime", "Thriller"), "8.6", "FBI agents study the psychology of serial killers.", BookLeatherTheme.CRIMSON_CHARCOAL),
                    s(19, "The Queen's Gambit", "2020", "tt10048342", listOf("Drama"), "8.5", "A chess prodigy's rise amid personal struggles.", BookLeatherTheme.ANTIQUE_BRONZE),
                    s(20, "The Bear", "2022-", "tt14452776", listOf("Drama", "Comedy"), "8.6", "A chef returns home to run a family sandwich shop.", BookLeatherTheme.MIDNIGHT_TEAL)
                )
            ),
            ShelfRack(
                id = "ws_shelf_3",
                title = "Global Hits & Genre Favourites",
                rangeLabel = "21 – 30",
                kind = ShelfMediaKind.SERIES,
                theme = BookLeatherTheme.ROYAL_INDIGO,
                books = listOf(
                    s(21, "The Office (US)", "2005-2013", "tt0386676", listOf("Comedy", "Workplace"), "9.0", "The everyday absurdities of a paper company's staff.", BookLeatherTheme.MIDNIGHT_TEAL),
                    s(22, "Friends", "1994-2004", "tt0108778", listOf("Sitcom", "Comedy"), "8.9", "Six friends navigate relationships and adulthood.", BookLeatherTheme.ROYAL_INDIGO),
                    s(23, "The Walking Dead", "2010-2022", "tt1520211", listOf("Horror", "Drama"), "8.1", "Survivors struggle after a zombie apocalypse.", BookLeatherTheme.CRIMSON_CHARCOAL),
                    s(24, "Lost", "2004-2010", "tt0411008", listOf("Mystery", "Adventure"), "8.3", "Plane-crash survivors discover an island's secrets.", BookLeatherTheme.EMERALD_FOREST),
                    s(25, "Westworld", "2016-2022", "tt0475784", listOf("Sci-Fi", "Thriller"), "8.5", "A futuristic theme park questions consciousness and control.", BookLeatherTheme.ANTIQUE_BRONZE),
                    s(26, "House of the Dragon", "2022-", "tt11198330", listOf("Fantasy", "Drama"), "8.4", "The Targaryen family faces a succession struggle.", BookLeatherTheme.BURGUNDY),
                    s(27, "The Boys", "2019-", "tt1190634", listOf("Superhero", "Satire"), "8.7", "A group takes on corrupt, abusive superheroes.", BookLeatherTheme.CRIMSON_CHARCOAL),
                    s(28, "Narcos", "2015-2017", "tt2707408", listOf("Crime", "Biography"), "8.8", "The rise of drug cartels and the fight against them.", BookLeatherTheme.ANTIQUE_BRONZE),
                    s(29, "Money Heist", "2017-2021", "tt6468322", listOf("Heist", "Thriller"), "8.2", "A mastermind leads high-stakes, carefully planned heists.", BookLeatherTheme.BURGUNDY),
                    s(30, "Vikings", "2013-2020", "tt2306299", listOf("Historical", "Action"), "8.5", "The journeys, raids and rivalries of Norse warriors.", BookLeatherTheme.MIDNIGHT_TEAL)
                )
            ),
            ShelfRack(
                id = "ws_shelf_4",
                title = "Indian Must-Watch Series",
                rangeLabel = "31 – 40",
                kind = ShelfMediaKind.SERIES,
                theme = BookLeatherTheme.ANTIQUE_BRONZE,
                books = listOf(
                    s(31, "Scam 1992", "2020", "tt12392504", listOf("Financial", "Crime", "Drama"), "9.3", "The rise of Harshad Mehta and a major market scandal.", BookLeatherTheme.ANTIQUE_BRONZE, country = "Indian"),
                    s(32, "The Family Man", "2019-", "tt9544034", listOf("Spy", "Action", "Thriller"), "8.7", "An intelligence officer balances security and family.", BookLeatherTheme.MIDNIGHT_TEAL, country = "Indian"),
                    s(33, "Panchayat", "2020-", "tt12004706", listOf("Comedy", "Drama"), "9.0", "A graduate adjusts to work in a village panchayat.", BookLeatherTheme.EMERALD_FOREST, country = "Indian"),
                    s(34, "Sacred Games", "2018-2019", "tt6077448", listOf("Crime", "Mystery"), "8.5", "A Mumbai officer is pulled into a criminal conspiracy.", BookLeatherTheme.BURGUNDY, country = "Indian"),
                    s(35, "Paatal Lok", "2020-", "tt9680440", listOf("Crime", "Thriller"), "8.1", "A police officer investigates an assassination plot.", BookLeatherTheme.CRIMSON_CHARCOAL, country = "Indian"),
                    s(36, "Kota Factory", "2019-2024", "tt9432978", listOf("Coming-of-age", "Drama"), "9.0", "Students face pressure and competitive exam preparation.", BookLeatherTheme.CRIMSON_CHARCOAL, country = "Indian"),
                    s(37, "Aspirants", "2021-", "tt14392248", listOf("Drama"), "9.2", "Friends pursue India's civil services.", BookLeatherTheme.ROYAL_INDIGO, country = "Indian"),
                    s(38, "Mirzapur", "2018-", "tt6473300", listOf("Crime", "Action"), "8.4", "Rival families battle for power in the crime world.", BookLeatherTheme.BURGUNDY, country = "Indian"),
                    s(39, "Delhi Crime", "2019-", "tt9398466", listOf("Crime", "Police"), "8.5", "Police investigations inspired by real cases in Delhi.", BookLeatherTheme.MIDNIGHT_TEAL, country = "Indian"),
                    s(40, "Rocket Boys", "2022-2023", "tt15079718", listOf("Historical", "Biography"), "8.9", "Scientists help shape India's early nuclear and space programmes.", BookLeatherTheme.ANTIQUE_BRONZE, country = "Indian")
                )
            )
        )
    }

    val allMovies: List<ShelfBook> by lazy { movieRacks.flatMap { it.books } }
    val allSeries: List<ShelfBook> by lazy { seriesRacks.flatMap { it.books } }
}
