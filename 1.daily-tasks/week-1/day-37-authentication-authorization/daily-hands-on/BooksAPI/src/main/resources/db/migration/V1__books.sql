CREATE TABLE authors (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL UNIQUE
);

CREATE TABLE books (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(150) NOT NULL,
    price DOUBLE NOT NULL CHECK (price > 0),
    isbn VARCHAR(25),
    FOREIGN KEY (author) REFERENCES authors(name)
);

INSERT INTO authors(name) VALUES ('James Gosling'), ('Guido van Rossum'), ('John Smith');
INSERT INTO books(title, author, price) VALUES
    ('Java Programming', 'James Gosling', 499),
    ('Python Basics', 'Guido van Rossum', 399),
    ('Spring Boot Essentials', 'John Smith', 599);
