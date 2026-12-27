import {categories} from '../constants/marketplace';

export default function ShopImage({shop}) {
  const image=shop.images?.[0]||shop.imageUrl;
  const category=categories.find(item=>item.value===shop.category);
  return image?<img className="shopImage" src={image} alt={`${shop.name} shop`}/>:<div className={`shopImage shopPlaceholder ${category?.tone||'other'}`}><span>{category?.icon||'⌂'}</span><small>{shop.town||'Daltonganj'}</small></div>;
}
