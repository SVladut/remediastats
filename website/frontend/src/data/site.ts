import home from '../../content/acasa.json';
import directory from '../../content/farmacii.json';
import blog from '../../content/blog.json';
import topics from '../../content/topics.json';
import manifest from './image-variants.json';

export { home, blog, topics };
export const contactPhones = [
  { name: 'Hutanu Radu', phone: '0755 016 778' },
  { name: 'Hutanu Oana', phone: '0744 403 883' },
];
export const pharmacy = {
  ...directory,
  locations: [
    ...directory.locations,
    {
      id: 'loc5',
      name: 'Ungureni',
      program: ['Program:', 'Luni - Vineri: 8:00 - 16:00', 'Sâmbătă: 8:00 - 13:00', 'Duminică: 9:00 - 12:00'],
      contact: ['Contact:'],
      phone: 'Nr telefon: 0785 552 755',
      address: 'Adresă: Strada Eugen Neculau nr. 9 (DN29), Plopenii Mari, comuna Ungureni, Botoșani',
      image: null,
      map: 'https://www.google.com/maps?cid=6872692783200408136&output=embed',
      directions: 'https://maps.app.goo.gl/meNsmGFQ11PYAUXe6?g_st=aw',
    },
  ],
};
export const pharmacyLocationNames = new Intl.ListFormat('ro').format(pharmacy.locations.map(({ name }) => name));
export const photos = manifest as Record<string, {
  width: number;
  height: number;
  variants: { path: string; width: number }[];
}>;

export const siteName = 'Farmacia Remedia';
export const logo = home.images.find(({ src }) => src.endsWith('/97.jpeg'))!;
export const anpc = home.images.find(({ src }) => src.endsWith('/anpc-logo.png'))!;
export const anpcUrl = 'https://anpc.ro/';
export const pharmacyIds = ['corni', 'suharau', 'sulita', 'mihalaseni', 'ungureni'];
export const navigation = [
  { href: '/despre-noi', text: 'Despre noi' },
  { href: '/farmacii', text: 'Farmacii' },
  { href: '/blog', text: 'Blog' },
];
export const blogTopics = [
  { id: 'toate', label: 'Toate', href: '/blog' },
  { id: 'sanatate', label: 'Sănătate', href: '/blog?categorie=sanatate' },
  { id: 'dieta', label: 'Dietă', href: '/blog?categorie=dieta' },
];
export const articlePaths: Record<string, string> = {
  '7': '/blog/lacrimi-artificiale',
  '6': '/blog/dieta-in-artroza',
  '5': '/blog/fasceita-necrozanta',
  '4': '/blog/holter-de-tensiune',
  '3': '/blog/acid-uric',
};

export function isoDate(date: string) {
  return date.split('/').reverse().join('-');
}
