-- Sample data for movies table (PostgreSQL compatible)
INSERT INTO movies (title, description, genre, release_year, director, duration_minutes, price, created_at, updated_at) VALUES
('The Shawshank Redemption', 'Two imprisoned men bond over a number of years, finding solace and eventual redemption through acts of common decency.', 'Drama', 1994, 'Frank Darabont', 142, 9.99, NOW(), NOW()),
('The Godfather', 'The aging patriarch of an organized crime dynasty transfers control of his clandestine empire to his reluctant son.', 'Crime', 1972, 'Francis Ford Coppola', 175, 12.99, NOW(), NOW()),
('The Dark Knight', 'When the menace known as the Joker wreaks havoc and chaos on the people of Gotham, Batman must accept one of the greatest psychological and physical tests.', 'Action', 2008, 'Christopher Nolan', 152, 11.99, NOW(), NOW()),
('Pulp Fiction', 'The lives of two mob hitmen, a boxer, a gangster and his wife intertwine in four tales of violence and redemption.', 'Crime', 1994, 'Quentin Tarantino', 154, 10.99, NOW(), NOW()),
('Forrest Gump', 'The presidencies of Kennedy and Johnson, the Vietnam War, the Watergate scandal and other historical events unfold from the perspective of an Alabama man.', 'Drama', 1994, 'Robert Zemeckis', 142, 8.99, NOW(), NOW()),
('Inception', 'A thief who steals corporate secrets through the use of dream-sharing technology is given the inverse task of planting an idea.', 'Sci-Fi', 2010, 'Christopher Nolan', 148, 13.99, NOW(), NOW()),
('The Matrix', 'A computer programmer is led to fight an underground war against powerful computers who have constructed his entire reality with a system called the Matrix.', 'Sci-Fi', 1999, 'The Wachowskis', 136, 9.99, NOW(), NOW()),
('Goodfellas', 'The story of Henry Hill and his life in the mob, covering his relationship with his wife Karen Hill and his mob partners.', 'Crime', 1990, 'Martin Scorsese', 146, 10.99, NOW(), NOW()),
('The Lord of the Rings: The Return of the King', 'Gandalf and Aragorn lead the World of Men against Sauron''s army to draw his gaze from Frodo and Sam as they approach Mount Doom.', 'Fantasy', 2003, 'Peter Jackson', 201, 14.99, NOW(), NOW()),
('Interstellar', 'A team of explorers travel through a wormhole in space in an attempt to ensure humanity''s survival.', 'Sci-Fi', 2014, 'Christopher Nolan', 169, 12.99, NOW(), NOW());

-- Sample data for clients table
INSERT INTO clients (email, first_name, last_name, created_at, updated_at) VALUES
('john.doe@email.com', 'John', 'Doe', NOW(), NOW()),
('jane.smith@email.com', 'Jane', 'Smith', NOW(), NOW()),
('bob.johnson@email.com', 'Bob', 'Johnson', NOW(), NOW()),
('alice.brown@email.com', 'Alice', 'Brown', NOW(), NOW()),
('charlie.wilson@email.com', 'Charlie', 'Wilson', NOW(), NOW());
