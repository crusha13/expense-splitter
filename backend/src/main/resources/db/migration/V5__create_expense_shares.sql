CREATE TABLE expense_shares (
    expense_id      BIGINT NOT NULL,
    user_id         BIGINT NOT NULL,
    share_pence     BIGINT NOT NULL,
    PRIMARY KEY (expense_id, user_id),
    FOREIGN KEY (expense_id) REFERENCES expenses (expense_id),
    FOREIGN KEY (user_id) REFERENCES users (user_id),
    CHECK (share_pence >= 0)
);

CREATE INDEX idx_expense_shares_user_id ON expense_shares (user_id);