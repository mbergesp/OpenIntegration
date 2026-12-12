import { build } from 'esbuild';
import { fileURLToPath } from 'node:url';
import { dirname, join } from 'node:path';

const here = dirname(fileURLToPath(import.meta.url));
await build({
    entryPoints: [join(here, 'plugin.tsx')],
    outfile: join(here, 'plugin.js'),
    bundle: true, format: 'esm', target: 'es2022',
    jsx: 'transform', jsxFactory: 'React.createElement', jsxFragment: 'React.Fragment',
    external: ['@oie/web-api', '@oie/web-ui', '@oie/web-shell'],
    legalComments: 'none'
});
console.log('webadmin/web/plugin.js generado');
