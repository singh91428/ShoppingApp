import {useCallback,useState} from 'react';
import {api} from '../lib/api';

export function useOwnerProducts() {
  const [products,setProducts]=useState([]);
  const [busy,setBusy]=useState(false);
  const [error,setError]=useState('');

  const load=useCallback(async()=>{
    setBusy(true);setError('');
    try { const records=await api('/api/owner/products');setProducts(records);return records; }
    catch(err) { setError(err.message);throw err; }
    finally { setBusy(false); }
  },[]);

  const save=useCallback(async(id,product)=>{
    setBusy(true);setError('');
    try { await api(id?`/api/owner/products/${id}`:'/api/owner/products',{method:id?'PUT':'POST',body:JSON.stringify(product)});return await load(); }
    catch(err) { setError(err.message);throw err; }
    finally { setBusy(false); }
  },[load]);

  const remove=useCallback(async(id)=>{
    setBusy(true);setError('');
    try { await api(`/api/owner/products/${id}`,{method:'DELETE'});return await load(); }
    catch(err) { setError(err.message);throw err; }
    finally { setBusy(false); }
  },[load]);

  return {products,busy,error,setError,load,save,remove};
}
