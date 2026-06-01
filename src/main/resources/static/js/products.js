/** Product image helpers — local real photos, always reliable */
const CATEGORY_SLUG = {
  BEER: 'beer', WHISKY: 'whisky', RUM: 'rum',
  VODKA: 'vodka', BRANDY: 'brandy', GIN: 'gin'
};

function resolveProductImage(product) {
  const url = product?.imageUrl || '';
  if (url.startsWith('/images/')) return url;

  const cat = (product?.category || 'BEER').toUpperCase();
  const slug = CATEGORY_SLUG[cat] || 'beer';
  const id = product?.id || product?.productId || 1;
  const variant = (id % 4) + 1;
  return `/images/products/${slug}-${variant}.jpg`;
}

function handleProductImageError(img, category) {
  img.onerror = null;
  const slug = CATEGORY_SLUG[(category || 'BEER').toUpperCase()] || 'beer';
  img.src = `/images/products/${slug}-1.jpg`;
}
