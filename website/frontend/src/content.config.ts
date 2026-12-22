import { defineCollection } from 'astro:content';
import { glob } from 'astro/loaders';
import { z } from 'astro/zod';

const blog = defineCollection({
  loader: glob({ base: './src/content/blog', pattern: '**/*.md' }),
  schema: z.object({
    title: z.string(),
    excerpt: z.string(),
    sourceId: z.string(),
    author: z.string(),
    authorLabel: z.string(),
    date: z.string(),
    image: z.url(),
    alt: z.string(),
  }),
});

export const collections = { blog };
