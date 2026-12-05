import LocalizationHandler from "common/js/LocalizationHandler";
import localizationData from "./new_file_localization.json";
import "./new_file.css";
import { useParams } from "react-router";
import { useEffect, useState } from "react";
import NotificationService from "common/js/notification/NotificationService";
import { hasValue, isBlank } from "common/js/Utils";
import create from "./NewFileSaver";
import Header from "common/component/Header";
import ListItemTitle from "../../common/list_item_title/ListItemTitle";
import ParentSelector from "../../common/parent_selector/ParentSelector";
import FileInput from "common/component/input/FileInput";
import Footer from "common/component/Footer";
import Button from "common/component/input/Button";
import { ToastContainer } from "react-toastify";
import Spinner from "common/component/Spinner";
import { NOTEBOOK_NEW_PAGE, NOTEBOOK_PAGE } from "../../NotebookEndpoints";

const NewFilePage = () => {
    const localizationHandler = new LocalizationHandler(localizationData);
    document.title = localizationHandler.get("title");

    const { parent } = useParams();
    const [parentId, setParentId] = useState(parent === "null" ? null : parent);
    const [listItemTitle, setListItemTitle] = useState("");
    const [file, setFile] = useState(null);
    const [spinnerCount, setSpinnerCount] = useState(0);
    const handleDisplaySpinner = (show) => {
        if (show) {
            setSpinnerCount(c => c + 1);
        } else {
            setSpinnerCount(c => Math.max(0, c - 1));
        }
    };

    useEffect(() => NotificationService.displayStoredMessages(), []);
    useEffect(() => updateListItemTitle(), [file]);

    const updateListItemTitle = () => {
        if(!hasValue(file)){
            return;
        }

        if (!isBlank(listItemTitle)) {
            return;
        }

        setListItemTitle(file.fileName);
    }

    const save = async () => {
        const fileUploadSuccessful = await create(listItemTitle, file, parentId, handleDisplaySpinner);
        if (fileUploadSuccessful) {
            window.location.href = NOTEBOOK_PAGE;
        };
    }

    return (
        <div id="notebook-new-file" className="main-page">
            <Header label={localizationHandler.get("page-title")} />

            <main id="notebook-new-file-main">
                <ListItemTitle
                    inputId="notebook-new-file-title"
                    placeholder={localizationHandler.get("file-title")}
                    setListItemTitle={setListItemTitle}
                    value={listItemTitle}
                />

                <ParentSelector
                    parentId={parentId}
                    setParentId={setParentId}
                    setDisplaySpinner={handleDisplaySpinner}
                />

                <div id="notebook-new-file-content-wrapper">
                    <FileInput
                        id="notebook-new-file-input"
                        onchangeCallback={setFile}
                    />
                </div>
            </main>

            <Footer
                rightButtons={[
                    <Button
                        key="back-button"
                        id="notebook-new-file-back-button"
                        label={localizationHandler.get("back")}
                        onclick={() => window.location.href = NOTEBOOK_NEW_PAGE.assembleUrl({ parent: parent })}
                    />,
                    <Button
                        key="home-button"
                        id="notebook-new-file-home-button"
                        label={localizationHandler.get("home")}
                        onclick={() => window.location.href = NOTEBOOK_PAGE}
                    />
                ]}

                centerButtons={[
                    <Button
                        key="create-button"
                        id="notebook-new-file-create-button"
                        label={localizationHandler.get("create")}
                        onclick={() => save()}
                    />
                ]}
            />

            <ToastContainer />

            {spinnerCount > 0 && <Spinner />}
        </div>
    );
}

export default NewFilePage;