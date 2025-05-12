DELIMITER $$
CREATE PROCEDURE add_movie(
    IN title VARCHAR(100),
    IN movieYear INT,
    IN director VARCHAR(100),
    IN starName VARCHAR(100),
    IN starBirthYear INT,
    IN genreName VARCHAR(32)
)
BEGIN
    DECLARE movieId VARCHAR(10);
    DECLARE starId VARCHAR(10);
    DECLARE genreId INT;
    DECLARE maxMovieId VARCHAR(10);
    DECLARE maxStarId VARCHAR(10);
    DECLARE numericPart INT;

START TRANSACTION;


-- Inserting movie
SELECT MAX(id) INTO maxMovieId FROM movies;
SET numericPart = CAST(SUBSTRING(maxMovieId, 3) AS UNSIGNED) + 1;
SET movieId = CONCAT('tt', LPAD(numericPart, 7, '0'));
INSERT INTO movies(id, title, year, director)
VALUES (movieId, title, movieYear, director);


-- inserting star
SELECT id INTO starId
FROM stars
WHERE name = starName
LIMIT 1;

IF starId IS NULL THEN
    SELECT MAX(id) INTO maxStarId FROM stars;
    SET numericPart = CAST(SUBSTRING(maxStarId, 3) AS UNSIGNED) + 1;
    SET starId = CONCAT('nm', LPAD(numericPart, 7, '0'));
    INSERT INTO stars(id, name, birthYear)
    VALUES (starId, starName, IF(starBirthYear = 0, NULL, starBirthYear));
END IF;

INSERT IGNORE INTO stars_in_movies(starId, movieId)
VALUES (starId, movieId);


-- inserting genre
SELECT id INTO genreId
FROM genres
WHERE name = genreName
LIMIT 1;

IF genreId IS NULL THEN
    INSERT INTO genres(name)
    VALUES (genreName);
    SET genreId = LAST_INSERT_ID();
END IF;
INSERT IGNORE INTO genres_in_movies(genreId, movieId)
VALUES (genreId, movieId);

COMMIT;

SELECT movieId AS 'movieId', starId AS 'starId', genreId AS 'genreId';
END
$$
DELIMITER ;