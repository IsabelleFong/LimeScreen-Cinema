export default {
    async fetch(request: Request, env: any) {
        const url = new URL(request.url);
        const cors = {
            'Access-Control-Allow-Origin': '*',
            'Access-Control-Allow-Methods': 'GET, PUT, OPTIONS',
            'Access-Control-Allow-Headers': 'Content-Type'
        };

        if (request.method === 'OPTIONS') {
            return new Response(null, { headers: cors });
        }

        if (url.pathname.startsWith('/api/upload') && request.method === 'PUT') {
            const key = url.searchParams.get('key');
            if (!key) return new Response('Missing key', { status: 400, headers: cors });

            await env.MY_BUCKET.put(key, request.body, {
                httpMetadata: { contentType: request.headers.get('Content-Type') || 'application/octet-stream' }
            });
            return new Response(JSON.stringify({ key }), { headers: { ...cors, 'Content-Type': 'application/json' } });
        }

        if (url.pathname.startsWith('/images/')) {
            const key = url.pathname.replace('/images/', '');
            const object = await env.MY_BUCKET.get(key);
            if (!object) return new Response('Not found', { status: 404, headers: cors });

            const headers = new Headers(cors);
            object.writeHttpMetadata(headers);
            return new Response(object.body, { headers });
        }

        return new Response('Not found', { status: 404 });
    }
}