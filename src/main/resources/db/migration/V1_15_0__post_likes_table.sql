CREATE TABLE public.post_likes (
    id         bigint GENERATED ALWAYS AS IDENTITY,
    post_id    bigint      NOT NULL,
    user_id    bigint      NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT post_likes_pkey PRIMARY KEY (id),
    CONSTRAINT post_likes_post_id_fkey FOREIGN KEY (post_id) REFERENCES public.post (id) ON DELETE CASCADE,
    CONSTRAINT post_likes_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users (id) ON DELETE CASCADE,
    CONSTRAINT post_likes_post_id_user_id_key UNIQUE (post_id, user_id)
);

CREATE INDEX idx_post_likes_user_id ON public.post_likes (user_id);
