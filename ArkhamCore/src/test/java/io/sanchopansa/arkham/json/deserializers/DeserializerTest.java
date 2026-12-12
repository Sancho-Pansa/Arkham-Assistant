package io.sanchopansa.arkham.json.deserializers;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import io.sanchopansa.arkham.core.Expansion;
import io.sanchopansa.arkham.core.Phase;
import io.sanchopansa.arkham.core.cards.*;
import io.sanchopansa.arkham.core.investigators.Blessing;
import io.sanchopansa.arkham.core.investigators.Investigator;
import io.sanchopansa.arkham.core.investigators.InvestigatorDefinition;
import io.sanchopansa.arkham.core.investigators.StartingProperty;
import io.sanchopansa.arkham.core.locations.Location;
import io.sanchopansa.arkham.core.monsters.Ancient;
import io.sanchopansa.arkham.core.monsters.Gate;
import io.sanchopansa.arkham.core.monsters.Monster;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class DeserializerTest {
    static GsonBuilder gBuilder;

    @BeforeEach
    public void setUp() {
        gBuilder = new GsonBuilder();
    }

    @AfterEach
    public void tearDown() {
        gBuilder = new GsonBuilder();
    }

    @Test
    @DisplayName("Investigators")
    public void InvestigatorDeserializationTest() throws IOException, URISyntaxException {
        var investigatorCollection = new DeserializerTest()
                .getStreamFromResourcesFile("Investigators.json")
                .collect(Collectors.joining());
        gBuilder.registerTypeAdapter(Investigator.class, new InvestigatorDeserializer());
        var investigators = gBuilder.create().fromJson(investigatorCollection, Investigator[].class);
        assertTrue(investigators.length > 0, "Array of investigators is not empty");
        Arrays.stream(investigators).forEach(System.out::println);
    }

    @Nested
    @DisplayName("Investigator Definitions")
    final class InvestigatorDefinitionDeserializerTest {
        private InvestigatorDefinition[] definitions;

        @BeforeEach
        void deserialize() throws IOException, URISyntaxException {
            String json;
            try (var lines = getStreamFromResourcesFile("Investigators.json")) {
                json = lines.collect(Collectors.joining());
            }
            definitions = new GsonBuilder()
                    .registerTypeAdapter(InvestigatorDefinition.class, new InvestigatorDefinitionDeserializer())
                    .create()
                    .fromJson(json, InvestigatorDefinition[].class);
        }

        @Test
        void checkCorrectFields() {
            InvestigatorDefinition joe = Arrays
                    .stream(definitions)
                    .filter(d -> d.name().equals("Джо Даймонд"))
                    .findFirst()
                    .orElseThrow();
            assertEquals("Полицейский участок", joe.location());
            assertEquals("Интуиция", joe.abilities().get(0).name());

            assertEquals(2, joe.startingProperty().commonItems().random());
            assertEquals("Пистолет 45-го калибра", joe.startingProperty().commonItems().fixed().get(0));
        }

        @Test
        void checkOptionalFields() {
            InvestigatorDefinition jaquelin = Arrays
                    .stream(definitions)
                    .filter(d -> d.name().equals("Жаклин Файн"))
                    .findFirst()
                    .orElseThrow();

            assertEquals(Blessing.NONE, jaquelin.blessing());
            assertTrue(jaquelin.canLoan());
            assertFalse(jaquelin.hasLoan());
            assertFalse(jaquelin.retainer());
            assertFalse(jaquelin.cultist());
        }

        @Test
        void checkRareFields() {
            InvestigatorDefinition yorick = Arrays
                    .stream(definitions)
                    .filter(d -> d.name().equals("Уильям Йорик"))
                    .findFirst()
                    .orElseThrow();
            InvestigatorDefinition akachi = Arrays
                    .stream(definitions)
                    .filter(d -> d.name().equals("Акачи Ониеле"))
                    .findFirst()
                    .orElseThrow();
            InvestigatorDefinition wendi = Arrays
                    .stream(definitions)
                    .filter(d -> d.name().equals("Венди Адамс"))
                    .findFirst()
                    .orElseThrow();
            InvestigatorDefinition mary = Arrays
                    .stream(definitions)
                    .filter(d -> d.name().equals("Сестра Мэри"))
                    .findFirst()
                    .orElseThrow();
            InvestigatorDefinition rex = Arrays
                    .stream(definitions)
                    .filter(d -> d.name().equals("Рекс Мерфи"))
                    .findFirst()
                    .orElseThrow();

            assertTrue(yorick.startingProperty().trophies() > 0);
            assertTrue(akachi.startingProperty().gates() > 0);
            assertFalse(wendi.canLoan());
            assertEquals(Blessing.BLESSED, mary.blessing());
            assertEquals(Blessing.CURSED, rex.blessing());
        }

        @Test
        void checkImmutableList() {
            ArrayList<String> mutableList = new ArrayList<>();
            mutableList.add("Лишение силы");
            StartingProperty.CardGroup cardGroup = new StartingProperty.CardGroup(1, mutableList);
            mutableList.set(0, "Поиск Врат");

            assertNotEquals(mutableList.get(0), cardGroup.fixed().get(0));
        }
    }

    @Nested
    @DisplayName("Common Items")
    final class CommonItemDeserializerTest extends AbstractItemDeserializerTest<CommonItem> {

        @Override
        protected CommonItem[] deserializeCards() throws IOException, URISyntaxException {
            String json;
            try (var lines = getStreamFromResourcesFile("CommonItems.json")) {
                json = lines.collect(Collectors.joining());
            }

            return new GsonBuilder()
                    .registerTypeAdapter(CommonItem.class, new CommonItemDeserializer())
                    .create()
                    .fromJson(json, CommonItem[].class);
        }

        @Override
        protected Set<Expansion> expectedExpansions() {
            return Set.of(
                    Expansion.VANILLA,
                    Expansion.TLatT,
                    Expansion.DUNWICH,
                    Expansion.TKiY,
                    Expansion.KINGSPORT
            ); // Простые вещи есть только в этих дополнениях
        }

        @Override
        protected Map<Expansion, Long> expectedCounts() {
            return Map.of(
                    Expansion.VANILLA, 22L,
                    Expansion.TLatT, 4L,
                    Expansion.DUNWICH, 10L,
                    Expansion.TKiY, 8L,
                    Expansion.KINGSPORT, 8L
            );
        }

        @Test
        void hasSomeItems() {
            CommonItem reference1 = new CommonItem(Expansion.DUNWICH,
                    "Кастет",
                    3,
                    "PHYSICAL",
                    0,
                    null,
                    new CardEffect(
                            null,
                            Phase.ANY,
                            BonusStats.createBuilder().combat(1).build()
                    )

            );
            CommonItem reference2 = new CommonItem(
                    Expansion.KINGSPORT,
                    "Виски",
                    1,
                    "NONE",
                    0,
                    new CardEffect(
                            "Задействуйте эту карту, чтобы сократить на 1 любую потерю рассудка вашим сыщиком.",
                            Phase.ANY,
                            BonusStats.ZERO
                    ),
                    null
            );
            assertTrue(Arrays.asList(cards).contains(reference1));
            assertTrue(Arrays.asList(cards).contains(reference2));
        }
    }

    @Nested
    @DisplayName("Unique Items")
    final class UniqueItemDeserializerTest extends AbstractItemDeserializerTest<UniqueItem> {

        @Override
        protected UniqueItem[] deserializeCards() throws IOException, URISyntaxException {
            String json;
            try (var lines = getStreamFromResourcesFile("UniqueItems.json")) {
                json = lines.collect(Collectors.joining());
            }

            return new GsonBuilder()
                    .registerTypeAdapter(UniqueItem.class, new UniqueItemDeserializer())
                    .create()
                    .fromJson(json, UniqueItem[].class);
        }

        @Override
        protected Set<Expansion> expectedExpansions() {
            return Set.of(
                    Expansion.VANILLA,
                    Expansion.TLatT,
                    Expansion.DUNWICH,
                    Expansion.TKiY,
                    Expansion.KINGSPORT,
                    Expansion.TBGotW
            ); // Уникальные вещи есть только в этих дополнениях
        }

        @Override
        protected Map<Expansion, Long> expectedCounts() {
            return Map.of(
                    Expansion.VANILLA, 26L,
                    Expansion.TBGotW, 6L,
                    Expansion.DUNWICH, 24L,
                    Expansion.TKiY, 16L,
                    Expansion.KINGSPORT, 7L,
                    Expansion.TLatT, 4L
            );
        }

        @Test
        void hasSomeItems() {
            AbstractItem reference1 = new UniqueItem(Expansion.VANILLA,
                    "Знак Древних",
                    5,
                    "NONE",
                    0,
                    new CardEffect(
                            "Закрывая врата, отдайте по 1 единице здоровья и рассудка, а эту карту уберите в коробку. Теперь вам не надо проверять навык и расходовать улики, чтобы закрыть и запечатать врата. Кроме того, снимите с трека на листе Древнего один жетон безысходности.",
                            Phase.ARKHAM_ENCOUNTER,
                            BonusStats.ZERO
                    ),
                    null
            );
            AbstractItem reference2 = new UniqueItem(
                    Expansion.TKiY,
                    "Алтарь Древнего Бога",
                    5,
                    "NONE",
                    0,
                    null,
                    new CardEffect(
                            "Получив эту карту, положите ее на любую улицу Аркхэма по своему выбору. Любой сыщик, закончивший движение на этой улице, может потратить здоровье в количестве, не превышающем значение его собранности. За каждое потраченное здоровье сыщик восстанавливает 1 рассудок.",
                            Phase.ANY,
                            BonusStats.ZERO
                    )
            );
            assertTrue(Arrays.asList(cards).contains(reference1));
            assertTrue(Arrays.asList(cards).contains(reference2));
        }
    }

    @Nested
    @DisplayName("Spells")
    final class SpellDeserializerTest extends AbstractGameElementDeserializerTest<Spell> {

        @Override
        protected Spell[] deserializeCards() throws IOException, URISyntaxException {
            String json;
            try (var lines = getStreamFromResourcesFile("Spells.json")) {
                json = lines.collect(Collectors.joining());
            }

            return new GsonBuilder()
                    .registerTypeAdapter(Spell.class, new SpellDeserializer())
                    .create()
                    .fromJson(json, Spell[].class);
        }

        @Override
        protected Set<Expansion> expectedExpansions() {
            return Set.of(
                    Expansion.VANILLA,
                    Expansion.TLatT,
                    Expansion.CotDP,
                    Expansion.DUNWICH,
                    Expansion.TKiY,
                    Expansion.KINGSPORT,
                    Expansion.TBGotW
            );
        }

        @Override
        protected Map<Expansion, Long> expectedCounts() {
            return Map.of(
                    Expansion.VANILLA, 11L,
                    Expansion.TLatT, 6L,
                    Expansion.CotDP, 7L,
                    Expansion.DUNWICH, 10L,
                    Expansion.TKiY, 6L,
                    Expansion.KINGSPORT, 4L,
                    Expansion.TBGotW, 3L
            );
        }

        @Test
        void handsHaveCorrectRange() {
            Arrays.stream(cards).forEach(item -> assertTrue(item.getHands() >= 0 && item.getHands() < 3, item.getName()));
        }
    }

    @Nested
    @DisplayName("Skills")
    final class SkillDeserializerTest extends AbstractGameElementDeserializerTest<SkillCard> {

        @Override
        protected SkillCard[] deserializeCards() throws IOException, URISyntaxException {
            String json;
            try (var lines = getStreamFromResourcesFile("Skills.json")) {
                json = lines.collect(Collectors.joining());
            }

            return new GsonBuilder()
                    .registerTypeAdapter(SkillCard.class, new SkillDeserializer())
                    .create()
                    .fromJson(json, SkillCard[].class);
        }

        @Override
        protected Set<Expansion> expectedExpansions() {
            return Set.of(
                    Expansion.VANILLA,
                    Expansion.DUNWICH,
                    Expansion.KINGSPORT,
                    Expansion.MISKATONIC
            );
        }

        @Override
        protected Map<Expansion, Long> expectedCounts() {
            return Map.of(
                    Expansion.VANILLA, 10L,
                    Expansion.DUNWICH, 11L,
                    Expansion.KINGSPORT, 12L,
                    Expansion.MISKATONIC, 7L
            );
        }
    }

    @Nested
    @DisplayName("Allies")
    final class AllyDeserializerTest extends AbstractGameElementDeserializerTest<Ally> {

        @Override
        protected Ally[] deserializeCards() throws IOException, URISyntaxException {
            String json;
            try (var lines = getStreamFromResourcesFile("Allies.json")) {
                json = lines.collect(Collectors.joining());
            }

            return new GsonBuilder()
                    .registerTypeAdapter(Ally.class, new AllyDeserializer())
                    .create()
                    .fromJson(json, Ally[].class);
        }

        @Override
        protected Set<Expansion> expectedExpansions() {
            return Set.of(
                    Expansion.VANILLA,
                    Expansion.DUNWICH,
                    Expansion.KINGSPORT,
                    Expansion.CotDP
            );
        }

        @Override
        protected Map<Expansion, Long> expectedCounts() {
            return Map.of(
                    Expansion.VANILLA, 11L,
                    Expansion.DUNWICH, 5L,
                    Expansion.KINGSPORT, 11L,
                    Expansion.CotDP, 7L
            );
        }
    }

    @Test
    public void MonsterDeserializationTest() throws IOException, URISyntaxException {
        var monsterCollection = new DeserializerTest()
                .getStreamFromResourcesFile("Monsters.json")
                .collect(Collectors.joining());
        gBuilder.registerTypeAdapter(Monster.class, new MonsterDeserializer());
        var monsters = gBuilder.create().fromJson(monsterCollection, Monster[].class);
        assertTrue(monsters.length > 0);

    }

    @Test
    public void GateDeserializerTest() throws IOException, URISyntaxException {
        var monsterCollection = new DeserializerTest()
                .getStreamFromResourcesFile("Gates.json")
                .collect(Collectors.joining());
        gBuilder.registerTypeAdapter(Gate.class, new GateDeserializer());
        var gates = gBuilder.create().fromJson(monsterCollection, Gate[].class);
        assertTrue(gates.length > 0);

    }

    @Test
    public void AncientDeserializerTest() throws IOException, URISyntaxException {
        var monsterCollection = new DeserializerTest()
                .getStreamFromResourcesFile("Monsters.json")
                .collect(Collectors.joining());
        gBuilder.registerTypeAdapter(Monster.class, new MonsterDeserializer());
        HashSet<Monster> monsters = new HashSet<>(Arrays.asList(gBuilder.create().fromJson(monsterCollection, Monster[].class)));

        var ancientCollection = new DeserializerTest()
                .getStreamFromResourcesFile("Ancients.json")
                .collect(Collectors.joining());
        gBuilder.registerTypeAdapter(Ancient.class, new AncientDeserializer(monsters));
        var ancients = gBuilder.create().fromJson(ancientCollection, Ancient[].class);
        assertTrue(ancients.length > 0);

    }

    @Test
    public void CountedCollectionTest() throws IOException, URISyntaxException {
        var monsterCollection = new DeserializerTest()
                .getStreamFromResourcesFile("Monsters.json")
                .collect(Collectors.joining());
        java.lang.reflect.Type type = new TypeToken<Map<String, Integer>>() {
        }.getType();
        gBuilder.registerTypeAdapter(type, new CardCountDeserializer());
        Map<String, Integer> monsterCountMap = gBuilder.create().fromJson(monsterCollection, type);
        assertFalse(monsterCountMap.isEmpty());

    }

    @Test
    public void LocationDeserializerTest() throws IOException, URISyntaxException {
        var locationJson = new DeserializerTest()
                .getStreamFromResourcesFile("ArkhamMap.json")
                .collect(Collectors.joining());
        Type mapTypeToken = new TypeToken<Map<String, Location>>() {
        }.getType();
        gBuilder.registerTypeAdapter(mapTypeToken, new LocationDeserializer());
        Gson gson = gBuilder.create();

        JsonElement a = gson.fromJson(locationJson, JsonElement.class);
        JsonElement nodesJson = a.getAsJsonObject().get("graph").getAsJsonObject().get("nodes");

        Map<String, Location> map = gson.fromJson(nodesJson, mapTypeToken);
        assertFalse(map.isEmpty());
        map.forEach((k, v) -> System.out.printf("%s :: %s%n", k, v));
    }

    /**
     * @param filename Имя JSON'а (корневой директорией считается resources/)
     * @return Стрим из файла
     * @throws NullPointerException Если файла не существует
     * @throws IOException          Ошибка чтения
     */
    private Stream<String> getStreamFromResourcesFile(String filename) throws NullPointerException, IOException, URISyntaxException {
        URL resource = getClass().getClassLoader().getResource(filename);
        if(resource == null) {
            throw new IOException("Requested file was not found!");
        }
        Path p = Paths.get(resource.toURI());
        return Files.lines(p, StandardCharsets.UTF_8);
    }
}
