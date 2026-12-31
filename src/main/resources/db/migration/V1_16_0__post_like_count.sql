ALTER TABLE public.post ADD COLUMN like_count bigint NOT NULL DEFAULT 0;

UPDATE public.post p
SET like_count = (SELECT count(*) FROM public.post_likes l WHERE l.post_id = p.id);

ALTER TABLE public.post ADD CONSTRAINT post_like_count_not_negative CHECK (like_count >= 0);
