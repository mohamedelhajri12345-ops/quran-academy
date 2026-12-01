-- ============================================================
-- Quran Academy — Supabase / PostgreSQL schema
-- Run this file once in the Supabase SQL editor.
-- Every table is protected by row level security.
-- ============================================================

create extension if not exists "pgcrypto";

-- ---------- content ----------

create table if not exists public.courses (
    id uuid primary key default gen_random_uuid(),
    slug text unique not null,
    title_ar text not null,
    description_ar text,
    track text not null check (track in ('reading','tajweed','memorization','understanding')),
    is_published boolean not null default false,
    sort_order int not null default 0,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.lessons (
    id uuid primary key default gen_random_uuid(),
    course_id uuid references public.courses(id) on delete cascade,
    slug text not null,
    title_ar text not null,
    summary_ar text,
    explanation_ar jsonb not null default '[]'::jsonb,   -- array of Arabic paragraphs
    examples jsonb not null default '[]'::jsonb,          -- [{text, note}]
    is_published boolean not null default false,
    sort_order int not null default 0,
    created_at timestamptz not null default now(),
    unique (course_id, slug)
);

-- Quranic references are stored as coordinates only.
-- The verse text itself is never stored here, so it can never be altered:
-- the app always resolves surah/ayah from the verified bundled text.
create table if not exists public.quran_refs (
    id uuid primary key default gen_random_uuid(),
    lesson_id uuid references public.lessons(id) on delete cascade,
    surah int not null check (surah between 1 and 114),
    ayah int not null check (ayah between 1 and 286),
    note_ar text
);

create table if not exists public.exercises (
    id uuid primary key default gen_random_uuid(),
    lesson_id uuid references public.lessons(id) on delete cascade,
    kind text not null check (kind in ('mcq','true_false','fill_blank','word_order','tajweed_id','match_letters')),
    prompt_ar text not null,
    options jsonb not null default '[]'::jsonb,
    correct_index int not null default 0,
    explanation_ar text,
    sort_order int not null default 0
);

create table if not exists public.audio_resources (
    id uuid primary key default gen_random_uuid(),
    reciter_id text not null,
    reciter_name_ar text not null,
    surah int not null check (surah between 1 and 114),
    ayah_from int,
    ayah_to int,
    url text not null,
    license_note text,
    created_at timestamptz not null default now()
);

-- ---------- users and progress ----------

create table if not exists public.profiles (
    id uuid primary key references auth.users(id) on delete cascade,
    display_name text,
    email text,
    daily_goal_ayahs int not null default 5,
    streak_days int not null default 0,
    last_active_day date,
    created_at timestamptz not null default now()
);

create table if not exists public.lesson_progress (
    user_id uuid references auth.users(id) on delete cascade,
    lesson_id uuid references public.lessons(id) on delete cascade,
    completed boolean not null default false,
    best_score int not null default 0,
    updated_at timestamptz not null default now(),
    primary key (user_id, lesson_id)
);

create table if not exists public.memorization (
    user_id uuid references auth.users(id) on delete cascade,
    surah int not null,
    ayah int not null,
    memorized_at timestamptz not null default now(),
    needs_revision boolean not null default false,
    primary key (user_id, surah, ayah)
);

create table if not exists public.quiz_results (
    id uuid primary key default gen_random_uuid(),
    user_id uuid references auth.users(id) on delete cascade,
    course_id uuid references public.courses(id) on delete set null,
    score int not null,
    total int not null,
    taken_at timestamptz not null default now()
);

create table if not exists public.achievements (
    id text primary key,
    title_ar text not null,
    description_ar text,
    threshold int not null default 1
);

create table if not exists public.user_achievements (
    user_id uuid references auth.users(id) on delete cascade,
    achievement_id text references public.achievements(id) on delete cascade,
    unlocked_at timestamptz not null default now(),
    primary key (user_id, achievement_id)
);

-- ---------- admin ----------

-- Admins are identified by a row in admin_users. Never by a client-side flag.
create table if not exists public.admin_users (
    user_id uuid primary key references auth.users(id) on delete cascade,
    created_at timestamptz not null default now()
);

create or replace function public.is_admin()
returns boolean
language sql
stable
security definer
set search_path = public
as $$
    select exists (select 1 from public.admin_users where user_id = auth.uid());
$$;

-- ---------- row level security ----------

alter table public.courses enable row level security;
alter table public.lessons enable row level security;
alter table public.quran_refs enable row level security;
alter table public.exercises enable row level security;
alter table public.audio_resources enable row level security;
alter table public.profiles enable row level security;
alter table public.lesson_progress enable row level security;
alter table public.memorization enable row level security;
alter table public.quiz_results enable row level security;
alter table public.achievements enable row level security;
alter table public.user_achievements enable row level security;
alter table public.admin_users enable row level security;

-- Published content: readable by anyone. Writable by admins only.
create policy "read published courses" on public.courses
    for select using (is_published or public.is_admin());
create policy "admin write courses" on public.courses
    for all using (public.is_admin()) with check (public.is_admin());

create policy "read published lessons" on public.lessons
    for select using (is_published or public.is_admin());
create policy "admin write lessons" on public.lessons
    for all using (public.is_admin()) with check (public.is_admin());

create policy "read refs" on public.quran_refs
    for select using (true);
create policy "admin write refs" on public.quran_refs
    for all using (public.is_admin()) with check (public.is_admin());

create policy "read exercises" on public.exercises
    for select using (true);
create policy "admin write exercises" on public.exercises
    for all using (public.is_admin()) with check (public.is_admin());

create policy "read audio" on public.audio_resources
    for select using (true);
create policy "admin write audio" on public.audio_resources
    for all using (public.is_admin()) with check (public.is_admin());

create policy "read achievements" on public.achievements
    for select using (true);
create policy "admin write achievements" on public.achievements
    for all using (public.is_admin()) with check (public.is_admin());

-- Each user owns their own rows.
create policy "own profile" on public.profiles
    for all using (auth.uid() = id) with check (auth.uid() = id);

create policy "own progress" on public.lesson_progress
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "own memorization" on public.memorization
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "own quiz results" on public.quiz_results
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "own achievements" on public.user_achievements
    for all using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "admin reads admin_users" on public.admin_users
    for select using (public.is_admin());

-- ---------- profile bootstrap ----------

create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
    insert into public.profiles (id, email, display_name)
    values (new.id, new.email, coalesce(new.raw_user_meta_data->>'display_name', ''))
    on conflict (id) do nothing;
    return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
    after insert on auth.users
    for each row execute function public.handle_new_user();

-- ---------- seed achievements ----------

insert into public.achievements (id, title_ar, description_ar, threshold) values
    ('first_lesson', 'البداية', 'أكمل أول درس', 1),
    ('streak_3', 'المثابر', 'حافظ على سلسلة ثلاثة أيام', 3),
    ('memorize_10', 'حافظ عشر آيات', 'احفظ عشر آيات', 10),
    ('master_5', 'المتقن', 'أكمل خمسة دروس', 5)
on conflict (id) do nothing;
