alter table if exists nowcoder_contests
    add column if not exists paper_id bigint;

create unique index if not exists uk_nowcoder_contests_period_paper
    on nowcoder_contests(period_id, paper_id);
