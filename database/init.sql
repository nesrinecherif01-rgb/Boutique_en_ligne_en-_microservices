-- Crée la base de données du Customer Service.
-- IF NOT EXISTS évite une erreur si elle existe déjà.
-- utf8mb4 permet de stocker correctement les caractères Unicode.
-- utf8mb4_unicode_ci définit les règles de comparaison des caractères.
CREATE DATABASE IF NOT EXISTS customer_db
       CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Crée la base de données du Product Service.
CREATE DATABASE IF NOT EXISTS product_db
       CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- Crée la base de données du Order Service.
CREATE DATABASE IF NOT EXISTS order_db
       CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

--  CREATION DES UTILISATEURS MYSQL
-- Crée un utilisateur réservé au Customer Service.
-- Son mot de passe est change_me.
-- localhost signifie que la connexion est autorisée depuis
-- la machine locale.
CREATE USER IF NOT EXISTS 'customer_user'@'localhost'
       IDENTIFIED BY 'change_me';
-- Crée un utilisateur réservé au Product Service.
CREATE USER IF NOT EXISTS 'product_user'@'localhost'
       IDENTIFIED BY 'change_me';
-- Crée un utilisateur réservé au Order Service.
CREATE USER IF NOT EXISTS 'order_user'@'localhost'
       IDENTIFIED BY 'change_me';

       -- . ATTRIBUTION DES PRIVILEGES
-- Autorise customer_user à effectuer toutes les opérations
-- nécessaires sur customer_db uniquement.
GRANT ALL PRIVILEGES ON customer_db.*
       TO 'customer_user'@'localhost';
-- Autorise product_user à gérer product_db uniquement.
GRANT ALL PRIVILEGES ON product_db.*
          TO 'product_user'@'localhost';
-- Autorise order_user à gérer order_db uniquement.
GRANT ALL PRIVILEGES ON order_db.*
             TO 'order_user'@'localhost';
-- Actualise les privilèges MySQL.
FLUSH PRIVILEGES;
