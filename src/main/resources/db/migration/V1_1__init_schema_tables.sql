-- CUSTOMER TABLE
CREATE TABLE IF NOT EXISTS credit.customer
(
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name              VARCHAR(255)   NOT NULL,
    surname           VARCHAR(255)   NOT NULL,
    credit_limit      NUMERIC(19, 2) NOT NULL,
    used_credit_limit NUMERIC(19, 2) DEFAULT 0,
    username          VARCHAR(255)   NOT NULL UNIQUE,
    password          VARCHAR(255)   NOT NULL,
    role              VARCHAR(32)    NOT NULL
);

-- LOAN TABLE
CREATE TABLE IF NOT EXISTS credit.loan
(
    id                     BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id            BIGINT         NOT NULL,
    loan_amount            NUMERIC(19, 2) NOT NULL,
    number_of_installments INTEGER        NOT NULL,
    interest_rate          NUMERIC(5, 4)  NOT NULL,
    create_date            TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_paid                BOOLEAN   DEFAULT FALSE,
    CONSTRAINT fk_loan_customer FOREIGN KEY (customer_id) REFERENCES customer (id)
);

-- LOAN_INSTALLMENT TABLE
CREATE TABLE IF NOT EXISTS credit.loan_installment
(
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    loan_id      BIGINT         NOT NULL,
    amount       NUMERIC(19, 2) NOT NULL,
    paid_amount  NUMERIC(19, 2) DEFAULT 0,
    due_date     DATE           NOT NULL,
    payment_date DATE,
    is_paid      BOOLEAN        DEFAULT FALSE,
    CONSTRAINT fk_installment_loan FOREIGN KEY (loan_id) REFERENCES loan (id)
);

-- PARAMETER TABLE
CREATE TABLE IF NOT EXISTS credit.parameter
(
    id    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name  VARCHAR(255) NOT NULL UNIQUE,
    value VARCHAR(255) NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_loan_customer_id ON credit.loan (customer_id);
CREATE INDEX IF NOT EXISTS idx_installment_loan_id ON credit.loan_installment (loan_id);