-- Total par facture
SELECT i.id,i.customer_name,i.status,
    SUM(il.quantity * il.unit_price) AS total
    FROM invoice i
    LEFT JOIN invoice_line il ON i.id = il.invoice_id
    GROUP BY i.id, i.customer_name, i.status
    ORDER BY i.id;


-- Total des factures confirmées et payées
SELECT i.id,i.customer_name,i.status,
    SUM(il.quantity * il.unit_price) AS total
    FROM invoice i
    LEFT JOIN invoice_line il ON i.id = il.invoice_id
    WHERE i.status IN ('CONFIRMED', 'PAID')
    GROUP BY i.id, i.customer_name, i.status
    ORDER BY i.id;


--Totaux cumulés par statut
SELECT
    SUM(CASE WHEN i.status = 'PAID' THEN il.quantity * il.unit_price ELSE 0 END) AS total_paid,
    SUM(CASE WHEN i.status = 'CONFIRMED' THEN il.quantity * il.unit_price ELSE 0 END) AS total_confirmed,
    SUM(CASE WHEN i.status = 'DRAFT' THEN il.quantity * il.unit_price ELSE 0 END) AS total_draft

    FROM invoice i
    LEFT JOIN invoice_line il ON i.id = il.invoice_id;


-- Chiffres d'affaires pondérés
SELECT
    SUM(il.quantity * il.unit_price *
        CASE i.status
            WHEN 'PAID' THEN 1.0
            WHEN 'CONFIRMED' THEN 0.5
            WHEN 'DRAFT' THEN 0.0
        END
    ) AS weighted_turnover
    FROM invoice i
    LEFT JOIN invoice_line il ON i.id = il.invoice_id;


-- Totaux HT, TVA, TTC par facture
SELECT i.id,i.customer_name,i.status,
    SUM(il.quantity * il.unit_price) AS total_ht,
    ROUND(SUM(il.quantity * il.unit_price) * t.rate / 100, 2) AS total_tva,
    ROUND(SUM(il.quantity * il.unit_price) * (1 + t.rate / 100), 2) AS total_ttc
    FROM invoice i
    LEFT JOIN invoice_line il ON i.id = il.invoice_id
    CROSS JOIN
        (SELECT rate FROM tax_config WHERE label = 'TVA STANDARD' LIMIT 1) t
    GROUP BY i.id, i.customer_name, i.status, t.rate
    ORDER BY i.id;

-- Chiffres d'affaires TTC pondérés
SELECT
    ROUND(
        SUM(
            il.quantity * il.unit_price * (1 + t.rate / 100) *
            CASE i.status
                WHEN 'PAID' THEN 1.0      -- 100%
                WHEN 'CONFIRMED' THEN 0.5 -- 50%
                WHEN 'DRAFT' THEN 0.0     -- 0%
            END), 2
    ) AS weighted_turnover_ttc
    FROM invoice i
    LEFT JOIN invoice_line il ON i.id = il.invoice_id
    CROSS JOIN
        (SELECT rate FROM tax_config WHERE label = 'TVA STANDARD' LIMIT 1) t;