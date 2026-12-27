export async function api(path, options={}) {
  const response=await fetch(path,{credentials:'include',...options,headers:{...(options.body?{'Content-Type':'application/json'}:{}),...options.headers}});
  if(!response.ok){let message=`Request failed (${response.status})`;try{const body=await response.json();message=body.message||body.detail||message;}catch{}throw new Error(message);}
  if(response.status===204)return null;
  return response.json();
}
