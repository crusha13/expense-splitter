CREATE TABLE expenses (
    expense_id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    group_id        BIGINT NOT NULL,
    paid_by         BIGINT NOT NULL,
    title           VARCHAR(100) NOT NULL,
    amount_pence    BIGINT NOT NULL,
    expense_date    DATE DEFAULT CURRENT_DATE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    FOREIGN KEY (group_id) REFERENCES groups (group_id),
    FOREIGN KEY (paid_by) REFERENCES users (user_id),
    CHECK (amount_pence > 0 AND amount_pence <= 1000000)
);

CREATE INDEX idx_expenses_group_id ON expenses (group_id);