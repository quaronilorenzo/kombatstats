CREATE TABLE public.comments (
    id                bigint GENERATED ALWAYS AS IDENTITY,
    post_id           bigint      NOT NULL,
    author_id         bigint      NOT NULL,
    parent_comment_id bigint      NULL,
    body              text        NOT NULL,
    created_at        timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT comments_pkey PRIMARY KEY (id),
    CONSTRAINT comments_post_id_fkey FOREIGN KEY (post_id) REFERENCES public.post (id) ON DELETE CASCADE,
    CONSTRAINT comments_author_id_fkey FOREIGN KEY (author_id) REFERENCES public.users (id) ON DELETE CASCADE,
    CONSTRAINT comments_parent_comment_id_fkey FOREIGN KEY (parent_comment_id) REFERENCES public.comments (id) ON DELETE CASCADE,
    CONSTRAINT comments_body_not_blank CHECK (length(btrim(body)) > 0),
    CONSTRAINT comments_not_self_parent CHECK (parent_comment_id IS NULL OR parent_comment_id <> id)
);

CREATE INDEX idx_comments_post_id ON public.comments (post_id);
CREATE INDEX idx_comments_author_id ON public.comments (author_id);
CREATE INDEX idx_comments_parent_comment_id ON public.comments (parent_comment_id);
