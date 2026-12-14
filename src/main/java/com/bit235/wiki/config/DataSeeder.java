package com.bit235.wiki.config;

import com.bit235.wiki.model.Article;
import com.bit235.wiki.model.Category;
import com.bit235.wiki.repository.AdminRepository;
import com.bit235.wiki.repository.ArticleRepository;
import com.bit235.wiki.repository.CategoryRepository;
import com.bit235.wiki.service.AdminService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Fills the database the first time the application starts so the marker sees
 * a populated wiki immediately: 5 categories, 5 articles in every category
 * (25 articles in total).
 *
 * <p>This also creates the required test administrator: username "1" /
 * password "1". The password is hashed by {@link AdminService} exactly like
 * every other admin record, so no plain-text password is ever stored.</p>
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final AdminService adminService;
    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;

    public DataSeeder(AdminRepository adminRepository,
                      AdminService adminService,
                      CategoryRepository categoryRepository,
                      ArticleRepository articleRepository) {
        this.adminRepository = adminRepository;
        this.adminService = adminService;
        this.categoryRepository = categoryRepository;
        this.articleRepository = articleRepository;
    }

    @Override
    public void run(String... args) {
        seedAdmins();
        seedContent();
    }

    private void seedAdmins() {
        if (adminRepository.count() > 0) {
            return;
        }
        // Test account required by the brief: username 1, password 1 (stored as a BCrypt hash).
        adminService.register("1", "1");
        // A friendlier demo account for the live demonstration.
        adminService.register("admin", "admin123");
    }

    private void seedContent() {
        if (categoryRepository.count() > 0 || articleRepository.count() > 0) {
            return;
        }

        // ---- categories ----------------------------------------------------
        Category history = categoryRepository.save(new Category("History",
                "Political and social events that shaped the modern world."));
        Category biology = categoryRepository.save(new Category("Biology",
                "Living organisms, their behaviour and their classification."));
        Category programming = categoryRepository.save(new Category("Programming",
                "Software development concepts, languages and paradigms."));
        Category astronomy = categoryRepository.save(new Category("Astronomy",
                "Stars, planets, galaxies and the exploration of space."));
        Category geography = categoryRepository.save(new Category("Geography",
                "Countries, landforms and the physical features of the Earth."));

        // ---- History (5) ---------------------------------------------------
        article("The Industrial Revolution was the transition to new manufacturing processes in Great Britain, "
                + "continental Europe and the United States, from about 1760 to 1840. It moved production from small "
                + "workshops into factories powered by water and steam, and it changed where people lived, how they "
                + "worked and how goods were traded. Railways and the telegraph then carried people, goods and "
                + "information further and faster than ever before.",
                "Industrial Revolution", LocalDate.of(2023, 3, 12), history);

        article("The French Revolution was a period of radical political and social change in France that began with "
                + "the Estates General of 1789 and ended with the formation of the French Consulate in 1799. It "
                + "overthrew the monarchy, ended feudal privileges and spread the ideas of liberty, equality and "
                + "fraternity across Europe. The revolution also produced the Declaration of the Rights of Man and of "
                + "the Citizen.",
                "French Revolution", LocalDate.of(2023, 3, 14), history);

        article("The Renaissance was a period of European cultural, artistic and scientific renewal that began in "
                + "Italy in the 14th century. Scholars returned to classical Greek and Roman texts, and artists such as "
                + "Leonardo da Vinci and Michelangelo developed new techniques of perspective and anatomy. Printing "
                + "presses spread these ideas quickly, which helped to prepare the way for the Reformation and the "
                + "Scientific Revolution.",
                "Renaissance", LocalDate.of(2023, 3, 16), history);

        article("The Berlin Wall was a guarded concrete barrier that divided Berlin from 1961 to 1989. On 9 November "
                + "1989 the East German government announced that citizens could cross the border, and crowds began to "
                + "dismantle the wall with hammers and picks. The event became the symbol of the end of the Cold War "
                + "and was followed by German reunification in 1990.",
                "Fall of the Berlin Wall", LocalDate.of(2023, 3, 18), history);

        article("The American Revolution was an ideological and political revolution that occurred in British America "
                + "between 1765 and 1791. The Americans in the Thirteen Colonies formed independent states that "
                + "defeated the British in the American Revolutionary War (1775-1783), gaining independence from the "
                + "British Crown and establishing the United States as the first nation-state founded on Enlightenment "
                + "principles of liberal democracy.",
                "American Revolution", LocalDate.of(2023, 3, 20), history);

        // ---- Biology (5) ---------------------------------------------------
        article("Photosynthesis is the process by which green plants, algae and some bacteria convert light energy "
                + "into chemical energy. Using chlorophyll, they take in carbon dioxide and water and produce glucose "
                + "and oxygen, which is released into the atmosphere. Almost every food chain on Earth depends on this "
                + "process, and it is the main source of the oxygen we breathe.",
                "Photosynthesis", LocalDate.of(2023, 3, 13), biology);

        article("DNA, or deoxyribonucleic acid, is the molecule that carries the genetic instructions used in the "
                + "growth, development and reproduction of all known living organisms. It is made of two strands "
                + "twisted into a double helix, held together by pairs of bases: adenine with thymine, and cytosine "
                + "with guanine. The order of these bases encodes the proteins a cell can build.",
                "DNA", LocalDate.of(2023, 3, 15), biology);

        article("Evolution is the change in the heritable characteristics of biological populations over successive "
                + "generations. Individuals vary, and the variants that help survival and reproduction become more "
                + "common through natural selection. Evidence comes from fossils, comparative anatomy and DNA, and the "
                + "process explains both the diversity and the shared features of living things.",
                "Evolution", LocalDate.of(2023, 3, 17), biology);

        article("The immune system is a network of cells, tissues and organs that defends the body against pathogens "
                + "such as bacteria, viruses and parasites. It has an innate part that reacts quickly and an adaptive "
                + "part that learns to recognise specific invaders and remembers them. Vaccination works by training "
                + "the adaptive part with a harmless version of a pathogen.",
                "Immune system", LocalDate.of(2023, 3, 19), biology);

        article("Ants are eusocial insects of the family Formicidae and, along with the related wasps and bees, "
                + "belong to the order Hymenoptera. Ants evolved from vespoid wasp ancestors in the Cretaceous period "
                + "and diversified after the rise of flowering plants. More than 13,800 of an estimated total of 22,000 "
                + "species have been classified.",
                "Ants", LocalDate.of(2023, 3, 22), biology);

        // ---- Programming (5) -----------------------------------------------
        article("Java is a high-level, class-based, object-oriented programming language designed to have as few "
                + "implementation dependencies as possible. Code is compiled to bytecode that runs on the Java Virtual "
                + "Machine, so the same program works on Windows, macOS and Linux. Its large standard library and "
                + "strong tooling made it one of the most widely used languages for enterprise systems and Android "
                + "apps.",
                "Java", LocalDate.of(2023, 3, 21), programming);

        article("Recursion is a technique in which a method calls itself in order to solve a smaller version of the "
                + "same problem. Every recursive method needs a base case that stops the chain of calls, otherwise the "
                + "program runs out of stack space. It is a natural fit for tree structures, such as a file system or a "
                + "category hierarchy.",
                "Recursion", LocalDate.of(2023, 3, 23), programming);

        article("Version control is a system that records changes to files over time so that earlier versions can be "
                + "restored. Git stores a full snapshot of the project in a repository and lets each developer work on "
                + "a branch before merging the work back. This makes collaboration safer, because mistakes can be "
                + "undone and every change has an author and a message.",
                "Version control", LocalDate.of(2023, 3, 24), programming);

        article("Object-oriented programming (OOP) is a programming paradigm based on the concept of objects, which "
                + "can contain data and code. The data is in the form of fields (often known as attributes or "
                + "properties), and the code is in the form of procedures (often known as methods). Java, C# and "
                + "Python all support OOP.",
                "Object-oriented programming", LocalDate.of(2023, 3, 25), programming);

        article("SQL, or Structured Query Language, is the standard language for creating, reading, updating and "
                + "deleting data in a relational database. Statements such as SELECT, INSERT, UPDATE and DELETE work on "
                + "tables of rows and columns, and JOIN combines related tables. Because values are passed as bound "
                + "parameters, well written SQL also reduces the risk of injection attacks.",
                "SQL", LocalDate.of(2023, 4, 3), programming);

        // ---- Astronomy (5) -------------------------------------------------
        article("The Solar System consists of the Sun and the objects bound to it by gravity, including eight planets, "
                + "their moons, dwarf planets, asteroids and comets. The four inner planets are rocky, while the four "
                + "outer planets are giants made mostly of gas and ice. Sunlight takes about eight minutes to reach "
                + "Earth.",
                "Solar System", LocalDate.of(2023, 3, 26), astronomy);

        article("A black hole is a region of spacetime where gravity is so strong that nothing, not even light, can "
                + "escape from it. The theory of general relativity predicts that a sufficiently compact mass can "
                + "deform spacetime to form a black hole. The boundary of no escape is called the event horizon, and "
                + "the first image of a black hole was published in 2019.",
                "Black hole", LocalDate.of(2023, 3, 27), astronomy);

        article("The Milky Way is the galaxy that contains our Solar System. It is a barred spiral galaxy roughly "
                + "100,000 light years across and contains an estimated 100 to 400 billion stars. From a dark site it "
                + "appears as a faint band of light across the night sky, which is the view from inside the disc.",
                "Milky Way", LocalDate.of(2023, 3, 28), astronomy);

        article("A supernova is the explosive death of a star, bright enough to outshine an entire galaxy for a few "
                + "weeks. It happens when a massive star runs out of fuel and its core collapses, or when a white dwarf "
                + "in a binary system gains too much mass. Supernovae spread heavy elements such as iron into space, "
                + "and that material ends up in later stars and planets.",
                "Supernova", LocalDate.of(2023, 3, 31), astronomy);

        article("Mars is the fourth planet from the Sun and the second smallest in the Solar System. Its surface is "
                + "red because of iron oxide dust, and it has the largest volcano and one of the largest canyons known. "
                + "Mars has a thin carbon dioxide atmosphere and shows evidence that liquid water once flowed there, "
                + "which is why it is the main target of robotic exploration.",
                "Mars", LocalDate.of(2023, 4, 5), astronomy);

        // ---- Geography (5) -------------------------------------------------
        article("The Amazon River in South America is the largest river by discharge volume of water in the world. It "
                + "flows through the Amazon rainforest, the largest tropical rainforest on Earth, and its basin covers "
                + "about 40 per cent of the South American continent. The river supports thousands of species of fish, "
                + "including the piranha, and provides water and transport for millions of people.",
                "Amazon River", LocalDate.of(2023, 3, 29), geography);

        article("The Sahara is the largest hot desert in the world, covering about 9.2 million square kilometres of "
                + "North Africa. It is not only sand: rocky plateaus, gravel plains and mountains make up most of its "
                + "surface. Daytime temperatures are extreme and rainfall is very rare, yet oasis towns and nomadic "
                + "routes have crossed it for centuries.",
                "Sahara Desert", LocalDate.of(2023, 3, 30), geography);

        article("Mount Everest is the highest mountain above sea level, rising 8,849 metres in the Himalayas on the "
                + "border between Nepal and the Tibet Autonomous Region. The first confirmed ascent was by Edmund "
                + "Hillary and Tenzing Norgay in 1953. Climbers face low oxygen, extreme cold and sudden storms, and the "
                + "summit is only reachable in a short weather window.",
                "Mount Everest", LocalDate.of(2023, 4, 1), geography);

        article("The Great Barrier Reef is the largest coral reef system in the world, stretching more than 2,300 "
                + "kilometres off the coast of Queensland, Australia. It is built by billions of tiny coral animals and "
                + "supports thousands of species of fish, turtles and sharks. Rising sea temperatures cause coral "
                + "bleaching, which is now the reef's biggest threat.",
                "Great Barrier Reef", LocalDate.of(2023, 4, 2), geography);

        article("The Nile is a major north-flowing river in north-eastern Africa and is often described as the longest "
                + "river in the world, at about 6,650 kilometres. It flows through eleven countries and empties into the "
                + "Mediterranean Sea through a large delta. Ancient Egyptian agriculture depended on its yearly floods, "
                + "and today it still supplies water to millions of people.",
                "Nile", LocalDate.of(2023, 4, 4), geography);
    }

    /** Small helper so the seeding code above stays short and readable. */
    private void article(String content, String title, LocalDate createdDate, Category category) {
        articleRepository.save(new Article(title, content, createdDate, category));
    }
}