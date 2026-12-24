// Renders the free-text "body" saved by an admin for About Us,
// Contact Us and Return Policy. Kept intentionally simple (no rich
// text editor / HTML on the backend to sanitize): blocks are
// separated by a blank line, and a block starting with "## " renders
// as a small heading instead of a paragraph - enough structure for
// a return-policy-style page without needing markdown or HTML.
export default function SiteContentBody({ text, className = '' }) {
  if (!text) return null;

  const blocks = text.split(/\n\s*\n/).map((b) => b.trim()).filter(Boolean);

  return (
    <div className={className}>
      {blocks.map((block, i) => {
        if (block.startsWith('## ')) {
          return (
            <h2 key={i} className="mb-1 mt-5 font-medium first:mt-0">
              {block.slice(3).trim()}
            </h2>
          );
        }
        return (
          <p key={i} className="mb-4 last:mb-0 whitespace-pre-line">
            {block}
          </p>
        );
      })}
    </div>
  );
}
