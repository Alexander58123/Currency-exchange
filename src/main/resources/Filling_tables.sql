/* создание Currencies */
CREATE TABLE Currencies
(
    ID       INTEGER PRIMARY KEY AUTOINCREMENT,
    Code     varchar(50),
    FullName varchar(50),
    Sign     varchar(50)
);

/* наполнение Currencies */
INSERT INTO Currencies (ID, Code, FullName, Sign)
VALUES (NULL, 'AUD', 'Australian dollar', 'A$'),
       (NULL, 'USD', 'US Dollar', '$'),
       (NULL, 'EUR', 'Euro', '€'),
       (NULL, 'RUB', 'Russian Ruble', '₽'),
       (NULL, 'CNY', 'Yuan Renminbi', '¥'),
       (NULL, 'CZK', 'Czech Koruna', 'Kč'),
       (NULL, 'INR', 'Indian Rupee', '₹');

/* Создание ExchangeRates */
CREATE TABLE ExchangeRates
(
    ID               INTEGER PRIMARY KEY AUTOINCREMENT,
    BaseCurrencyId   INTEGER REFERENCES Currencies (id),
    TargetCurrencyId INTEGER REFERENCES Currencies (id),
    Rate             Decimal(6)
);

/* наполнение ExchangeRates */
INSERT INTO ExchangeRates (ID, BaseCurrencyId, TargetCurrencyId, Rate)
VALUES (NULL, 2, 1, 1.4),   -- USD to AUD
       (NULL, 2, 3, 0.86),  -- USD to EUR
       (NULL, 2, 4, 84.34), -- USD to RUB
       (NULL, 2, 5, 6.71), -- USD to CNY
       (NULL, 2, 6, 21.05), -- USD to CZK
       (NULL, 2, 7, 95.95), -- USD to INR

       (NULL, 3, 1, 1.62), -- EUR to AUD
       (NULL, 3, 2, 1.15), -- EUR to USD
       (NULL, 3, 4, 97.76), -- EUR to RUB
       (NULL, 3, 5, 7.74), -- EUR to CNY
       (NULL, 3, 6, 24.29), -- EUR to CZK
       (NULL, 3, 7, 110.68), -- EUR to INR